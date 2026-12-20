package com.macuguita.nugies_smp_tweaks.action.type.entity

import com.macuguita.nugies_smp_tweaks.registry.ModEntityActionTypes
import io.github.apace100.apoli.action.ActionConfiguration
import io.github.apace100.apoli.action.context.EntityActionContext
import io.github.apace100.apoli.action.type.EntityActionType
import io.github.apace100.apoli.condition.BiEntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import java.util.Optional

/**
 * Throws a stream of fairy dust along the caster's line of sight. The first creature it reaches takes
 * [damage] magic damage, and everything within [splashRadius] of it takes [splashDamage].
 */
class FairyDustEntityActionType(
	private val range: Double,
	private val damage: Float,
	private val splashRadius: Double,
	private val splashDamage: Float,
	private val knockback: Double,
	private val glowDuration: Int,
	private val biEntityCondition: Optional<BiEntityCondition>
) : EntityActionType() {

	override fun accept(context: EntityActionContext) {
		val caster = context.entity() as? LivingEntity ?: return
		val level = caster.level() as? ServerLevel ?: return

		val start = caster.eyePosition
		val direction = caster.lookAngle
		var end = start.add(direction.scale(range))
		val blockHit = level.clip(ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster))
		if (blockHit.type != HitResult.Type.MISS) end = blockHit.location

		val entityHit = ProjectileUtil.getEntityHitResult(
			level, caster, start, end,
			caster.boundingBox.expandTowards(end.subtract(start)).inflate(1.0)
		) { it is LivingEntity && it.isAlive && !it.isSpectator && it !is ArmorStand && canTarget(caster, it as LivingEntity) }

		val impact = entityHit?.location ?: end
		trail(level, start.add(0.0, -0.15, 0.0), impact)

		level.sendParticles(ParticleTypes.END_ROD, impact.x, impact.y, impact.z, 40, 0.6, 0.6, 0.6, 0.15)
		level.sendParticles(ParticleTypes.WAX_ON, impact.x, impact.y, impact.z, 60, 1.0, 1.0, 1.0, 0.3)
		level.playSound(null, caster.x, caster.y, caster.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5f, 1.8f)
		level.playSound(null, impact.x, impact.y, impact.z, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 1.5f, 1.0f)

		val primary = entityHit?.entity as? LivingEntity
		if (primary != null) {
			strike(level, caster, primary, damage, direction)
		}
		if (splashRadius > 0.0 && (primary != null || blockHit.type != HitResult.Type.MISS)) {
			val radiusSqr = splashRadius * splashRadius
			level.getEntitiesOfClass(LivingEntity::class.java, net.minecraft.world.phys.AABB.ofSize(impact, 0.0, 0.0, 0.0).inflate(splashRadius)) {
				it !== caster && it !== primary && it.isAlive && !it.isSpectator && it !is ArmorStand &&
					it.distanceToSqr(impact) <= radiusSqr && canTarget(caster, it)
			}.forEach { strike(level, caster, it, splashDamage, direction) }
		}
	}

	private fun canTarget(caster: LivingEntity, target: LivingEntity): Boolean =
		target !== caster && biEntityCondition.orElse(null)?.test(caster, target) != false

	private fun strike(level: ServerLevel, caster: LivingEntity, target: LivingEntity, amount: Float, direction: Vec3) {
		val type = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MAGIC)
		if (target.hurt(DamageSource(type, caster, caster), amount)) {
			target.knockback(knockback, -direction.x, -direction.z)
			if (glowDuration > 0) {
				target.addEffect(net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, glowDuration, 0), caster)
			}
			level.sendParticles(ParticleTypes.WAX_ON, target.x, target.y + target.bbHeight / 2.0, target.z, 25, 0.4, 0.5, 0.4, 0.2)
		}
	}

	private fun trail(level: ServerLevel, from: Vec3, to: Vec3) {
		val steps = (from.distanceTo(to) * 3).toInt().coerceAtLeast(1)
		val step = to.subtract(from).scale(1.0 / steps)
		var point = from
		for (i in 0 until steps) {
			point = point.add(step)
			level.sendParticles(ParticleTypes.WAX_ON, point.x, point.y, point.z, 2, 0.08, 0.08, 0.08, 0.02)
			if (i % 2 == 0) level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 1, 0.05, 0.05, 0.05, 0.01)
		}
	}

	override fun getConfig(): ActionConfiguration<*> = ModEntityActionTypes.FAIRY_DUST

	companion object {
		val DATA_FACTORY: TypedDataObjectFactory<FairyDustEntityActionType> = TypedDataObjectFactory.simple(
			SerializableData()
				.add("range", SerializableDataTypes.POSITIVE_DOUBLE, 24.0)
				.add("damage", SerializableDataTypes.POSITIVE_FLOAT, 20.0f)
				.add("splash_radius", SerializableDataTypes.NON_NEGATIVE_DOUBLE, 2.5)
				.add("splash_damage", SerializableDataTypes.NON_NEGATIVE_FLOAT, 10.0f)
				.add("knockback", SerializableDataTypes.NON_NEGATIVE_DOUBLE, 1.0)
				.add("glow_duration", SerializableDataTypes.NON_NEGATIVE_INT, 200)
				.add("bientity_condition", BiEntityCondition.DATA_TYPE.optional(), Optional.empty()),
			{ data ->
				FairyDustEntityActionType(
					data.get("range"),
					data.get("damage"),
					data.get("splash_radius"),
					data.get("splash_damage"),
					data.get("knockback"),
					data.get("glow_duration"),
					data.get("bientity_condition")
				)
			},
			{ action, serializableData ->
				serializableData.instance()
					.set("range", action.range)
					.set("damage", action.damage)
					.set("splash_radius", action.splashRadius)
					.set("splash_damage", action.splashDamage)
					.set("knockback", action.knockback)
					.set("glow_duration", action.glowDuration)
					.set("bientity_condition", action.biEntityCondition)
			}
		)
	}
}
