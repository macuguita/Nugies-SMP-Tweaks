package com.macuguita.nugies_smp_tweaks.registry

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import com.macuguita.nugies_smp_tweaks.condition.type.entity.BurrowCombatLockedEntityConditionType
import com.macuguita.nugies_smp_tweaks.condition.type.entity.BurrowOnSculkEntityConditionType
import com.macuguita.nugies_smp_tweaks.condition.type.entity.HostileEntityConditionType
import io.github.apace100.apoli.condition.ConditionConfiguration
import io.github.apace100.apoli.condition.type.EntityConditionType
import io.github.apace100.apoli.registry.ApoliRegistries
import net.minecraft.core.Registry

object ModEntityConditionTypes {
	val BURROW_ON_SCULK: ConditionConfiguration<BurrowOnSculkEntityConditionType> =
		register(ConditionConfiguration.simple(NugiesSMPTweaks.id("burrow_on_sculk"), ::BurrowOnSculkEntityConditionType))

	val BURROW_COMBAT_LOCKED: ConditionConfiguration<BurrowCombatLockedEntityConditionType> =
		register(ConditionConfiguration.simple(NugiesSMPTweaks.id("burrow_combat_locked"), ::BurrowCombatLockedEntityConditionType))

	val HOSTILE: ConditionConfiguration<HostileEntityConditionType> =
		register(ConditionConfiguration.simple(NugiesSMPTweaks.id("hostile"), ::HostileEntityConditionType))

	fun register() {}

	@Suppress("UNCHECKED_CAST")
	private fun <T : EntityConditionType> register(config: ConditionConfiguration<T>): ConditionConfiguration<T> {
		val casted = config as ConditionConfiguration<EntityConditionType>
		Registry.register(ApoliRegistries.ENTITY_CONDITION_TYPE, casted.id(), casted)
		return config
	}
}
