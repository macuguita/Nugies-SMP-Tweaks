package com.macuguita.nugies_smp_tweaks.power.type

import com.macuguita.nugies_smp_tweaks.registry.ModPowerTypes
import io.github.apace100.apoli.component.PowerHolderComponent
import io.github.apace100.apoli.condition.BiEntityCondition
import io.github.apace100.apoli.condition.EntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.calio.data.SerializableData
import net.minecraft.world.entity.Entity
import java.util.Optional

/**
 * Prevents the power holder from riding vehicles matching [biEntityCondition] (actor = rider, target = vehicle).
 * Checked in EntityMixin#startRiding.
 */
class PreventRidingPowerType(
	private val biEntityCondition: Optional<BiEntityCondition>,
	condition: Optional<EntityCondition>
) : PowerType(condition) {

	override fun getConfig(): PowerConfiguration<*> = ModPowerTypes.PREVENT_RIDING

	fun doesPrevent(vehicle: Entity): Boolean =
		biEntityCondition.orElse(null)?.test(holder, vehicle) != false

	companion object {
		val DATA_FACTORY: TypedDataObjectFactory<PreventRidingPowerType> = createConditionedDataFactory(
			SerializableData()
				.add("bientity_condition", BiEntityCondition.DATA_TYPE.optional(), Optional.empty()),
			{ data, condition ->
				PreventRidingPowerType(
					data.get("bientity_condition"),
					condition
				)
			},
			{ powerType, serializableData ->
				serializableData.instance()
					.set("bientity_condition", powerType.biEntityCondition)
			}
		)

		@JvmStatic
		fun doesApply(rider: Entity, vehicle: Entity): Boolean =
			PowerHolderComponent.hasPowerType(rider, PreventRidingPowerType::class.java) { it.doesPrevent(vehicle) }
	}
}
