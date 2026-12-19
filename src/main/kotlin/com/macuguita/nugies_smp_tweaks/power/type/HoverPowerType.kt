package com.macuguita.nugies_smp_tweaks.power.type

import com.macuguita.nugies_smp_tweaks.registry.ModPowerTypes
import io.github.apace100.apoli.condition.EntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import java.util.Optional

/** Hold jump in mid-air to drift upwards for up to [maxTicks] ticks. Handled client side (HoverClientHandler). */
class HoverPowerType(
	val maxTicks: Int,
	val riseSpeed: Double,
	condition: Optional<EntityCondition>
) : PowerType(condition) {

	override fun getConfig(): PowerConfiguration<*> = ModPowerTypes.HOVER

	companion object {
		// Kept well under the 80 ticks after which vanilla kicks players for flying.
		const val DEFAULT_MAX_TICKS = 50
		const val DEFAULT_RISE_SPEED = 0.1

		val DATA_FACTORY: TypedDataObjectFactory<HoverPowerType> = createConditionedDataFactory(
			SerializableData()
				.add("max_ticks", SerializableDataTypes.POSITIVE_INT, DEFAULT_MAX_TICKS)
				.add("rise_speed", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_RISE_SPEED),
			{ data, condition ->
				HoverPowerType(
					data.get("max_ticks"),
					data.get("rise_speed"),
					condition
				)
			},
			{ powerType, serializableData ->
				serializableData.instance()
					.set("max_ticks", powerType.maxTicks)
					.set("rise_speed", powerType.riseSpeed)
			}
		)
	}
}
