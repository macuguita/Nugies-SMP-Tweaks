package com.macuguita.poppy_smp_tweaks.registry

import com.macuguita.poppy_smp_tweaks.PoppySMPTweaks
import com.macuguita.poppy_smp_tweaks.power.type.BurrowPowerType
import com.macuguita.poppy_smp_tweaks.power.type.DynamicLightPowerType
import com.macuguita.poppy_smp_tweaks.power.type.EcholocationPowerType
import com.macuguita.poppy_smp_tweaks.power.type.HitboxWidthPowerType
import com.macuguita.poppy_smp_tweaks.power.type.HoverPowerType
import com.macuguita.poppy_smp_tweaks.power.type.KeyHeldPowerType
import com.macuguita.poppy_smp_tweaks.power.type.PreventMobTargetPowerType
import com.macuguita.poppy_smp_tweaks.power.type.PreventRidingPowerType
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.apoli.registry.ApoliRegistries
import net.minecraft.core.Registry

object ModPowerTypes {
	val BURROW: PowerConfiguration<BurrowPowerType> =
		register(PowerConfiguration.of(PoppySMPTweaks.id("burrow"), BurrowPowerType.DATA_FACTORY))

	val DYNAMIC_LIGHT: PowerConfiguration<DynamicLightPowerType> =
		register(PowerConfiguration.of(PoppySMPTweaks.id("dynamic_light"), DynamicLightPowerType.DATA_FACTORY))

	val ECHOLOCATION: PowerConfiguration<EcholocationPowerType> =
		register(PowerConfiguration.of(PoppySMPTweaks.id("echolocation"), EcholocationPowerType.DATA_FACTORY))

	val HITBOX_WIDTH: PowerConfiguration<HitboxWidthPowerType> =
		register(PowerConfiguration.of(PoppySMPTweaks.id("hitbox_width"), HitboxWidthPowerType.DATA_FACTORY))

	val HOVER: PowerConfiguration<HoverPowerType> =
		register(PowerConfiguration.of(PoppySMPTweaks.id("hover"), HoverPowerType.DATA_FACTORY))

	val KEY_HELD: PowerConfiguration<KeyHeldPowerType> =
		register(PowerConfiguration.of(PoppySMPTweaks.id("key_held"), KeyHeldPowerType.DATA_FACTORY))

	val PREVENT_MOB_TARGET: PowerConfiguration<PreventMobTargetPowerType> =
		register(PowerConfiguration.of(PoppySMPTweaks.id("prevent_mob_target"), PreventMobTargetPowerType.DATA_FACTORY))

	val PREVENT_RIDING: PowerConfiguration<PreventRidingPowerType> =
		register(PowerConfiguration.of(PoppySMPTweaks.id("prevent_riding"), PreventRidingPowerType.DATA_FACTORY))

	fun register() {}

	@Suppress("UNCHECKED_CAST")
	private fun <T : PowerType> register(config: PowerConfiguration<T>): PowerConfiguration<T> {
		val casted = config as PowerConfiguration<PowerType>
		Registry.register(ApoliRegistries.POWER_TYPE, casted.id(), casted)
		return config
	}
}
