package com.macuguita.nugies_smp_tweaks.condition.type.entity

import com.macuguita.nugies_smp_tweaks.registry.ModEntityConditionTypes
import io.github.apace100.apoli.condition.ConditionConfiguration
import io.github.apace100.apoli.condition.context.EntityConditionContext
import io.github.apace100.apoli.condition.type.EntityConditionType
import net.minecraft.world.entity.monster.Enemy

/** True when the entity implements vanilla's [Enemy] marker interface (hostile mobs). */
class HostileEntityConditionType : EntityConditionType() {
	override fun test(context: EntityConditionContext): Boolean = context.entity() is Enemy

	override fun getConfig(): ConditionConfiguration<*> = ModEntityConditionTypes.HOSTILE
}
