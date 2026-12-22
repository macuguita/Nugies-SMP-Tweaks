package com.macuguita.poppy_smp_tweaks.power.type

import com.macuguita.poppy_smp_tweaks.registry.ModPowerTypes
import io.github.apace100.apoli.component.PowerHolderComponent
import io.github.apace100.apoli.condition.EntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import java.util.Optional

/**
 * Changes the width of the holder's hitbox without changing their height or looks.
 * Applied in LivingEntityMixin#getDimensions.
 */
class HitboxWidthPowerType(
	private val multiplier: Float,
	condition: Optional<EntityCondition>
) : PowerType(condition) {

	override fun getConfig(): PowerConfiguration<*> = ModPowerTypes.HITBOX_WIDTH

	override fun onAdded() {
		holder.refreshDimensions()
	}

	companion object {
		val DATA_FACTORY: TypedDataObjectFactory<HitboxWidthPowerType> = createConditionedDataFactory(
			SerializableData()
				.add("multiplier", SerializableDataTypes.POSITIVE_FLOAT),
			{ data, condition ->
				HitboxWidthPowerType(
					data.get("multiplier"),
					condition
				)
			},
			{ powerType, serializableData ->
				serializableData.instance()
					.set("multiplier", powerType.multiplier)
			}
		)

		@JvmStatic
		fun apply(entity: Entity, dimensions: EntityDimensions): EntityDimensions {
			val multiplier = PowerHolderComponent.getPowerTypes(entity, HitboxWidthPowerType::class.java)
				.fold(1.0f) { total, power -> total * power.multiplier }
			return if (multiplier == 1.0f) dimensions else dimensions.scale(multiplier, 1.0f)
		}
	}
}
