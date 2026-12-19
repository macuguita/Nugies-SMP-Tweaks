package com.macuguita.nugies_smp_tweaks.registry

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import com.macuguita.nugies_smp_tweaks.content.FireflyPoopBlock
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.PushReaction

object ModBlocks {
	val FIREFLY_POOP: FireflyPoopBlock = register(
		"firefly_poop",
		FireflyPoopBlock(
			BlockBehaviour.Properties.of()
				.noCollission()
				.noOcclusion()
				.instabreak()
				.lightLevel { 15 }
				.sound(SoundType.HONEY_BLOCK)
				.pushReaction(PushReaction.DESTROY)
		)
	)

	fun register() {}

	private fun <B : Block> register(name: String, block: B): B =
		Registry.register(BuiltInRegistries.BLOCK, NugiesSMPTweaks.id(name), block)
}
