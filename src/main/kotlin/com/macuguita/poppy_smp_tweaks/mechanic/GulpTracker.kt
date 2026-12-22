package com.macuguita.poppy_smp_tweaks.mechanic

import com.macuguita.poppy_smp_tweaks.action.type.entity.GulpEntityActionType
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.animal.AbstractFish
import net.minecraft.world.entity.animal.Bucketable
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.ElderGuardian
import net.minecraft.world.phys.Vec3
import java.util.UUID

/** Tracks active whale gulps so prey keep getting reeled in and eaten over the gulp duration. */
object GulpTracker {
	private val WATER_CATEGORIES = setOf(
		MobCategory.WATER_CREATURE,
		MobCategory.WATER_AMBIENT,
		MobCategory.UNDERGROUND_WATER_CREATURE,
		MobCategory.AXOLOTLS
	)

	private class ActiveGulp(
		val prey: MutableList<LivingEntity>,
		val duration: Int,
		val eatReach: Double,
		val pullSpeed: Double,
		var ticks: Int = 0
	)

	private val activeGulps = HashMap<UUID, ActiveGulp>()

	fun register() {
		ServerTickEvents.END_SERVER_TICK.register(::tick)
		ServerPlayConnectionEvents.DISCONNECT.register { handler, _ ->
			activeGulps.remove(handler.player.uuid)
		}
		ServerLifecycleEvents.SERVER_STOPPED.register {
			activeGulps.clear()
		}
	}

	fun startGulp(player: ServerPlayer, config: GulpEntityActionType) {
		val mouth = player.eyePosition
		val targets = player.level().getEntities(player, player.boundingBox.inflate(config.radius)) { entity ->
			val matchesType = entity is ItemEntity || isPrey(entity)
			matchesType &&
				config.biEntityCondition.orElse(null)?.test(player, entity) != false &&
				player.hasLineOfSight(entity)
		}
		val prey = targets.filterIsInstance<LivingEntity>()
		activeGulps[player.uuid] = ActiveGulp(
			prey = prey.toMutableList(),
			duration = config.duration,
			eatReach = config.eatReach,
			pullSpeed = config.pullSpeed
		)
		targets.forEach { pull(it, mouth, config.pullSpeed) }
		playSound(player, SoundEvents.PLAYER_BURP, 0.8f, 0.5f)
		player.serverLevel().sendParticles(ParticleTypes.BUBBLE_POP, mouth.x, mouth.y, mouth.z, 60, 2.0, 1.0, 2.0, 0.05)
	}

	/** Anything Impaling hurts, or that counts towards a water mob cap. Pets are safe: see [isPet]. */
	private fun isPrey(entity: Entity): Boolean {
		if (entity !is Mob || !entity.isAlive || isPet(entity) || entity is ElderGuardian) return false
		return entity.type.`is`(EntityTypeTags.SENSITIVE_TO_IMPALING) || entity.type.category in WATER_CATEGORIES
	}

	/** Tamed, name-tagged, leashed, or released from a bucket. */
	private fun isPet(mob: Mob): Boolean =
		mob.hasCustomName() ||
			mob.isLeashed ||
			(mob is OwnableEntity && mob.ownerUUID != null) ||
			(mob is Bucketable && mob.fromBucket())

	private fun pull(target: Entity, mouth: Vec3, speed: Double) {
		val offset = mouth.subtract(target.position())
		if (offset.lengthSqr() < 0.01) return
		target.deltaMovement = offset.normalize().scale(speed)
		target.hurtMarked = true
	}

	private fun tick(server: MinecraftServer) {
		for (player in server.playerList.players) {
			tickGulp(player)
		}
	}

	/** Keeps reeling prey in (their AI would swim off otherwise) and eats whatever reaches the whale. */
	private fun tickGulp(player: ServerPlayer) {
		val gulp = activeGulps[player.uuid] ?: return
		gulp.ticks++
		val mouth = player.eyePosition
		val iterator = gulp.prey.iterator()
		while (iterator.hasNext()) {
			val prey = iterator.next()
			if (!prey.isAlive || prey.level() !== player.level()) {
				iterator.remove()
			} else if (player.boundingBox.inflate(gulp.eatReach).intersects(prey.boundingBox)) {
				eat(player, prey)
				iterator.remove()
			} else {
				pull(prey, mouth, gulp.pullSpeed)
			}
		}
		if (gulp.ticks > gulp.duration || gulp.prey.isEmpty() || !player.isAlive) {
			activeGulps.remove(player.uuid)
		}
	}

	private fun eat(player: ServerPlayer, prey: LivingEntity) {
		// Small fish are a snack; squids, turtles, dolphins and the like are a proper meal.
		val big = prey !is AbstractFish
		player.foodData.eat(if (big) 6 else 3, 0.4f)
		player.heal(if (big) 4.0f else 2.0f)
		player.addEffect(MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100, 0, true, false, true))
		playSound(player, SoundEvents.GENERIC_EAT, 1.0f, 0.6f)
		player.serverLevel().sendParticles(ParticleTypes.HEART, player.x, player.eyeY, player.z, 3, 1.0, 0.5, 1.0, 0.0)
		prey.discard()
	}

	private fun playSound(player: ServerPlayer, sound: SoundEvent, volume: Float, pitch: Float) {
		player.level().playSound(null, player.x, player.y, player.z, sound, SoundSource.PLAYERS, volume, pitch)
	}
}
