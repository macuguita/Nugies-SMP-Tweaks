package com.macuguita.nugies_smp_tweaks.registry

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import com.macuguita.nugies_smp_tweaks.power.type.BurrowPowerType
import com.macuguita.nugies_smp_tweaks.power.type.DynamicLightPowerType
import com.macuguita.nugies_smp_tweaks.power.type.EcholocationPowerType
import com.macuguita.nugies_smp_tweaks.power.type.HoverPowerType
import com.macuguita.nugies_smp_tweaks.power.type.KeyHeldPowerType
import com.macuguita.nugies_smp_tweaks.power.type.PreventMobTargetPowerType
import com.macuguita.nugies_smp_tweaks.power.type.PreventRidingPowerType
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.apoli.registry.ApoliRegistries
import net.minecraft.core.Registry

object ModPowerTypes {
	val BURROW: PowerConfiguration<BurrowPowerType> =
		register(PowerConfiguration.of(NugiesSMPTweaks.id("burrow"), BurrowPowerType.DATA_FACTORY))

	val DYNAMIC_LIGHT: PowerConfiguration<DynamicLightPowerType> =
		register(PowerConfiguration.of(NugiesSMPTweaks.id("dynamic_light"), DynamicLightPowerType.DATA_FACTORY))

	val ECHOLOCATION: PowerConfiguration<EcholocationPowerType> =
		register(PowerConfiguration.of(NugiesSMPTweaks.id("echolocation"), EcholocationPowerType.DATA_FACTORY))

	val HOVER: PowerConfiguration<HoverPowerType> =
		register(PowerConfiguration.of(NugiesSMPTweaks.id("hover"), HoverPowerType.DATA_FACTORY))

	val KEY_HELD: PowerConfiguration<KeyHeldPowerType> =
		register(PowerConfiguration.of(NugiesSMPTweaks.id("key_held"), KeyHeldPowerType.DATA_FACTORY))

	val PREVENT_MOB_TARGET: PowerConfiguration<PreventMobTargetPowerType> =
		register(PowerConfiguration.of(NugiesSMPTweaks.id("prevent_mob_target"), PreventMobTargetPowerType.DATA_FACTORY))

	val PREVENT_RIDING: PowerConfiguration<PreventRidingPowerType> =
		register(PowerConfiguration.of(NugiesSMPTweaks.id("prevent_riding"), PreventRidingPowerType.DATA_FACTORY))

	fun register() {}

	@Suppress("UNCHECKED_CAST")
	private fun <T : PowerType> register(config: PowerConfiguration<T>): PowerConfiguration<T> {
		val casted = config as PowerConfiguration<PowerType>
		Registry.register(ApoliRegistries.POWER_TYPE, casted.id(), casted)
		return config
	}
}
