package com.macuguita.nugies_smp_tweaks.power.type

import com.macuguita.nugies_smp_tweaks.registry.ModPowerTypes
import io.github.apace100.apoli.condition.EntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.minecraft.core.particles.ParticleOptions
import java.util.Optional

/**
 * Makes a player emit light while the light around them is at most [maxAmbientLight] (15 means always).
 * The light can start with a burst, and can shed particles. Handled client side (DynamicLightHandler).
 */
class DynamicLightPowerType(
	val lightLevel: Int,
	val burstLightLevel: Int,
	val burstTicks: Int,
	val maxAmbientLight: Int,
	val particle: Optional<ParticleOptions>,
	condition: Optional<EntityCondition>
) : PowerType(condition) {

	override fun getConfig(): PowerConfiguration<*> = ModPowerTypes.DYNAMIC_LIGHT

	companion object {
		val DATA_FACTORY: TypedDataObjectFactory<DynamicLightPowerType> = createConditionedDataFactory(
			SerializableData()
				.add("light_level", SerializableDataTypes.INT, 10)
				.add("burst_light_level", SerializableDataTypes.INT, 15)
				.add("burst_ticks", SerializableDataTypes.INT, 0)
				.add("max_ambient_light", SerializableDataTypes.INT, 15)
				.add("particle", SerializableDataTypes.PARTICLE_EFFECT_OR_TYPE.optional(), Optional.empty()),
			{ data, condition ->
				DynamicLightPowerType(
					data.get("light_level"),
					data.get("burst_light_level"),
					data.get("burst_ticks"),
					data.get("max_ambient_light"),
					data.get("particle"),
					condition
				)
			},
			{ powerType, serializableData ->
				serializableData.instance()
					.set("light_level", powerType.lightLevel)
					.set("burst_light_level", powerType.burstLightLevel)
					.set("burst_ticks", powerType.burstTicks)
					.set("max_ambient_light", powerType.maxAmbientLight)
					.set("particle", powerType.particle)
			}
		)
	}
}
