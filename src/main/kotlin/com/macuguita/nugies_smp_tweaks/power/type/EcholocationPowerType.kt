package com.macuguita.nugies_smp_tweaks.power.type

import com.macuguita.nugies_smp_tweaks.registry.ModPowerTypes
import io.github.apace100.apoli.condition.EntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import java.util.Optional

/**
 * Lets the entity "see" through sound, like a warden.
 * Hearing runs server side (EcholocationHandler), visuals client side (EcholocationRenderer).
 */
class EcholocationPowerType(
	val range: Double,
	val nearStart: Float,
	val nearEnd: Float,
	val ambient: Float,
	val ringWidth: Float,
	val ringMaxRadius: Float,
	val blurRadius: Float,
	val clickCooldown: Int,
	condition: Optional<EntityCondition>
) : PowerType(condition) {

	override fun getConfig(): PowerConfiguration<*> = ModPowerTypes.ECHOLOCATION

	companion object {
		const val DEFAULT_RANGE = 16.0
		const val DEFAULT_NEAR_START = 3.0f
		const val DEFAULT_NEAR_END = 6.0f
		const val DEFAULT_AMBIENT = 0.02f
		const val DEFAULT_RING_WIDTH = 0.6f
		const val DEFAULT_RING_MAX_RADIUS = 18.0f
		const val DEFAULT_BLUR_RADIUS = 4.0f
		const val DEFAULT_CLICK_COOLDOWN = 40

		val DATA_FACTORY: TypedDataObjectFactory<EcholocationPowerType> = createConditionedDataFactory(
			SerializableData()
				.add("range", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_RANGE)
				.add("near_start", SerializableDataTypes.NON_NEGATIVE_FLOAT, DEFAULT_NEAR_START)
				.add("near_end", SerializableDataTypes.POSITIVE_FLOAT, DEFAULT_NEAR_END)
				.add("ambient", SerializableDataTypes.NON_NEGATIVE_FLOAT, DEFAULT_AMBIENT)
				.add("ring_width", SerializableDataTypes.POSITIVE_FLOAT, DEFAULT_RING_WIDTH)
				.add("ring_max_radius", SerializableDataTypes.POSITIVE_FLOAT, DEFAULT_RING_MAX_RADIUS)
				.add("blur_radius", SerializableDataTypes.NON_NEGATIVE_FLOAT, DEFAULT_BLUR_RADIUS)
				.add("click_cooldown", SerializableDataTypes.NON_NEGATIVE_INT, DEFAULT_CLICK_COOLDOWN),
			{ data, condition ->
				EcholocationPowerType(
					data.get("range"),
					data.get("near_start"),
					data.get("near_end"),
					data.get("ambient"),
					data.get("ring_width"),
					data.get("ring_max_radius"),
					data.get("blur_radius"),
					data.get("click_cooldown"),
					condition
				)
			},
			{ powerType, serializableData ->
				serializableData.instance()
					.set("range", powerType.range)
					.set("near_start", powerType.nearStart)
					.set("near_end", powerType.nearEnd)
					.set("ambient", powerType.ambient)
					.set("ring_width", powerType.ringWidth)
					.set("ring_max_radius", powerType.ringMaxRadius)
					.set("blur_radius", powerType.blurRadius)
					.set("click_cooldown", powerType.clickCooldown)
			}
		)
	}
}
