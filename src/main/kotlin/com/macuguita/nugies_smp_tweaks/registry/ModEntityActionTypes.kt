package com.macuguita.nugies_smp_tweaks.registry

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import com.macuguita.nugies_smp_tweaks.action.type.entity.FairyDustEntityActionType
import com.macuguita.nugies_smp_tweaks.action.type.entity.GulpEntityActionType
import com.macuguita.nugies_smp_tweaks.action.type.entity.SniffEntityActionType
import com.macuguita.nugies_smp_tweaks.action.type.entity.ZapEntityActionType
import io.github.apace100.apoli.action.ActionConfiguration
import io.github.apace100.apoli.action.type.EntityActionType
import io.github.apace100.apoli.registry.ApoliRegistries
import net.minecraft.core.Registry

object ModEntityActionTypes {
	val FAIRY_DUST: ActionConfiguration<FairyDustEntityActionType> =
		register(ActionConfiguration.of(NugiesSMPTweaks.id("fairy_dust"), FairyDustEntityActionType.DATA_FACTORY))

	val GULP: ActionConfiguration<GulpEntityActionType> =
		register(ActionConfiguration.of(NugiesSMPTweaks.id("gulp"), GulpEntityActionType.DATA_FACTORY))

	val SNIFF: ActionConfiguration<SniffEntityActionType> =
		register(ActionConfiguration.of(NugiesSMPTweaks.id("sniff"), SniffEntityActionType.DATA_FACTORY))

	val ZAP: ActionConfiguration<ZapEntityActionType> =
		register(ActionConfiguration.of(NugiesSMPTweaks.id("zap"), ZapEntityActionType.DATA_FACTORY))

	fun register() {}

	@Suppress("UNCHECKED_CAST")
	private fun <T : EntityActionType> register(config: ActionConfiguration<T>): ActionConfiguration<T> {
		val casted = config as ActionConfiguration<EntityActionType>
		Registry.register(ApoliRegistries.ENTITY_ACTION_TYPE, casted.id(), casted)
		return config
	}
}
