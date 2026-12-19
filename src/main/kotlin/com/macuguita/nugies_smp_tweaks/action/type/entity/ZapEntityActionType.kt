package com.macuguita.nugies_smp_tweaks.action.type.entity

import com.macuguita.nugies_smp_tweaks.registry.ModEntityActionTypes
import io.github.apace100.apoli.action.ActionConfiguration
import io.github.apace100.apoli.action.context.EntityActionContext
import io.github.apace100.apoli.action.type.EntityActionType
import io.github.apace100.apoli.condition.BiEntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.ArmorStand
import java.util.Optional

/**
 * A burst of electricity (uses [waterRadius] in water) that chains across wet creatures.
 * The entire chain is resolved immediately on execution.
 */
class ZapEntityActionType(
	private val radius: Double,
	private val waterRadius: Double,
	private val damage: Float,
	private val stunDuration: Int,
	private val chainRange: Double,
	private val chainFalloff: Float,
	private val maxJumps: Int,
	private val maxTargets: Int,
	private val biEntityCondition: Optional<BiEntityCondition>
) : EntityActionType() {

	override fun accept(context: EntityActionContext) {
		val caster = context.entity() as? LivingEntity ?: return
		val level = caster.level() as? ServerLevel ?: return
		val effectiveRadius = if (caster.isInWater) waterRadius else radius
		val damageType = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.LIGHTNING_BOLT)

		val hit = HashSet<LivingEntity>()
		var frontier = targetsAround(level, caster, caster, effectiveRadius).onEach {
			hit.add(it)
			shock(level, caster, it, damage, damageType)
		}

		var jumpDamage = damage
		var jumpsRemaining = maxJumps
		while (jumpsRemaining > 0 && frontier.isNotEmpty()) {
			jumpsRemaining--
			jumpDamage *= chainFalloff
			val next = ArrayList<LivingEntity>()
			for (from in frontier.filter { it.isInWaterOrRain }) {
				for (to in targetsAround(level, caster, from, chainRange)) {
					if (hit.size >= maxTargets || !to.isInWaterOrRain || !hit.add(to)) continue
					arc(level, from, to)
					shock(level, caster, to, jumpDamage, damageType)
					next.add(to)
				}
			}
			frontier = next
		}

		level.sendParticles(
			ParticleTypes.ELECTRIC_SPARK,
			caster.x, caster.y + 0.5, caster.z,
			(effectiveRadius * 25).toInt(),
			effectiveRadius * 0.4, 0.5, effectiveRadius * 0.4,
			0.3
		)
		level.playSound(null, caster.x, caster.y, caster.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.7f, 1.7f)
	}

	private fun targetsAround(level: ServerLevel, caster: LivingEntity, center: LivingEntity, range: Double): List<LivingEntity> {
		val rangeSqr = range * range
		return level.getEntitiesOfClass(LivingEntity::class.java, center.boundingBox.inflate(range)) { entity ->
			entity !== caster &&
				entity !== center &&
				entity.isAlive &&
				entity !is ArmorStand &&
				!entity.isSpectator &&
				entity.distanceToSqr(center) <= rangeSqr &&
				biEntityCondition.orElse(null)?.test(caster, entity) != false
		}
	}

	private fun shock(level: ServerLevel, caster: LivingEntity, target: LivingEntity, amount: Float, damageType: Holder<DamageType>) {
		if (target.hurt(DamageSource(damageType, caster), amount)) {
			if (stunDuration > 0) {
				target.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, stunDuration, 2), caster)
			}
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.x, target.y + target.bbHeight / 2.0, target.z, 15, 0.3, 0.4, 0.3, 0.2)
		}
	}

	private fun arc(level: ServerLevel, from: LivingEntity, to: LivingEntity) {
		val start = from.boundingBox.center
		val step = to.boundingBox.center.subtract(start)
		for (i in 1..12) {
			val point = start.add(step.scale(i / 12.0))
			level.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 2, 0.05, 0.05, 0.05, 0.0)
		}
	}

	override fun getConfig(): ActionConfiguration<*> = ModEntityActionTypes.ZAP

	companion object {
		const val DEFAULT_RADIUS = 4.0
		const val DEFAULT_WATER_RADIUS = 8.0
		const val DEFAULT_DAMAGE = 6.0f
		const val DEFAULT_STUN_DURATION = 60
		const val DEFAULT_CHAIN_RANGE = 4.0
		const val DEFAULT_CHAIN_FALLOFF = 0.75f
		const val DEFAULT_MAX_JUMPS = 4
		const val DEFAULT_MAX_TARGETS = 16

		val DATA_FACTORY: TypedDataObjectFactory<ZapEntityActionType> = TypedDataObjectFactory.simple(
			SerializableData()
				.add("radius", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_RADIUS)
				.add("water_radius", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_WATER_RADIUS)
				.add("damage", SerializableDataTypes.POSITIVE_FLOAT, DEFAULT_DAMAGE)
				.add("stun_duration", SerializableDataTypes.NON_NEGATIVE_INT, DEFAULT_STUN_DURATION)
				.add("chain_range", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_CHAIN_RANGE)
				.add("chain_falloff", SerializableDataTypes.POSITIVE_FLOAT, DEFAULT_CHAIN_FALLOFF)
				.add("max_jumps", SerializableDataTypes.NON_NEGATIVE_INT, DEFAULT_MAX_JUMPS)
				.add("max_targets", SerializableDataTypes.POSITIVE_INT, DEFAULT_MAX_TARGETS)
				.add("bientity_condition", BiEntityCondition.DATA_TYPE.optional(), Optional.empty()),
			{ data ->
				ZapEntityActionType(
					data.get("radius"),
					data.get("water_radius"),
					data.get("damage"),
					data.get("stun_duration"),
					data.get("chain_range"),
					data.get("chain_falloff"),
					data.get("max_jumps"),
					data.get("max_targets"),
					data.get("bientity_condition")
				)
			},
			{ action, serializableData ->
				serializableData.instance()
					.set("radius", action.radius)
					.set("water_radius", action.waterRadius)
					.set("damage", action.damage)
					.set("stun_duration", action.stunDuration)
					.set("chain_range", action.chainRange)
					.set("chain_falloff", action.chainFalloff)
					.set("max_jumps", action.maxJumps)
					.set("max_targets", action.maxTargets)
					.set("bientity_condition", action.biEntityCondition)
			}
		)
	}
}
