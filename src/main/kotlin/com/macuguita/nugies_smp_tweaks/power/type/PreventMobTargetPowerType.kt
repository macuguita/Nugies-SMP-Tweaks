package com.macuguita.nugies_smp_tweaks.power.type

import com.macuguita.nugies_smp_tweaks.registry.ModPowerTypes
import io.github.apace100.apoli.component.PowerHolderComponent
import io.github.apace100.apoli.condition.BiEntityCondition
import io.github.apace100.apoli.condition.EntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import java.util.Optional

/**
 * Prevents mobs matching [biEntityCondition] (actor = mob, target = holder) from targeting the power holder.
 * When [provokable] is true, hurting a mob allows it to retaliate until vanilla clears its lastHurtByMob.
 */
class PreventMobTargetPowerType(
	private val biEntityCondition: Optional<BiEntityCondition>,
	private val provokable: Boolean,
	condition: Optional<EntityCondition>
) : PowerType(condition) {

	override fun getConfig(): PowerConfiguration<*> = ModPowerTypes.PREVENT_MOB_TARGET

	fun doesPrevent(attacker: Mob): Boolean {
		if (provokable && attacker.lastHurtByMob === holder) return false
		return biEntityCondition.orElse(null)?.test(attacker, holder) != false
	}

	companion object {
		val DATA_FACTORY: TypedDataObjectFactory<PreventMobTargetPowerType> = createConditionedDataFactory(
			SerializableData()
				.add("bientity_condition", BiEntityCondition.DATA_TYPE.optional(), Optional.empty())
				.add("provokable", SerializableDataTypes.BOOLEAN, true),
			{ data, condition ->
				PreventMobTargetPowerType(
					data.get("bientity_condition"),
					data.get("provokable"),
					condition
				)
			},
			{ powerType, serializableData ->
				serializableData.instance()
					.set("bientity_condition", powerType.biEntityCondition)
					.set("provokable", powerType.provokable)
			}
		)

		/** True if [attacker] should leave [target] alone. */
		@JvmStatic
		fun shouldIgnore(attacker: LivingEntity, target: LivingEntity): Boolean {
			if (attacker !is Mob) return false
			return PowerHolderComponent.hasPowerType(target, PreventMobTargetPowerType::class.java) { it.doesPrevent(attacker) }
		}
	}
}
