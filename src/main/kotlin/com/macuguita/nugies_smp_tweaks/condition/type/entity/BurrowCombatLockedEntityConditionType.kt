package com.macuguita.nugies_smp_tweaks.condition.type.entity

import com.macuguita.nugies_smp_tweaks.power.type.BurrowPowerType
import com.macuguita.nugies_smp_tweaks.registry.ModEntityConditionTypes
import io.github.apace100.apoli.condition.ConditionConfiguration
import io.github.apace100.apoli.condition.context.EntityConditionContext
import io.github.apace100.apoli.condition.type.EntityConditionType

/** True while the entity is burrowed or in the brief emerge combat lockout window. */
class BurrowCombatLockedEntityConditionType : EntityConditionType() {
	override fun test(context: EntityConditionContext): Boolean =
		BurrowPowerType.isCombatLocked(context.entity())

	override fun getConfig(): ConditionConfiguration<*> = ModEntityConditionTypes.BURROW_COMBAT_LOCKED
}
