package com.macuguita.nugies_smp_tweaks.condition.type.entity

import com.macuguita.nugies_smp_tweaks.power.type.BurrowPowerType
import com.macuguita.nugies_smp_tweaks.registry.ModEntityConditionTypes
import io.github.apace100.apoli.condition.ConditionConfiguration
import io.github.apace100.apoli.condition.context.EntityConditionContext
import io.github.apace100.apoli.condition.type.EntityConditionType

/** True while the entity is currently burrowed on or adjacent to sculk blocks. */
class BurrowOnSculkEntityConditionType : EntityConditionType() {
	override fun test(context: EntityConditionContext): Boolean =
		BurrowPowerType.isBurrowedOnSculk(context.entity())

	override fun getConfig(): ConditionConfiguration<*> = ModEntityConditionTypes.BURROW_ON_SCULK
}
