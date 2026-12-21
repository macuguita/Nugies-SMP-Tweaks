package com.macuguita.poppy_smp_tweaks.registry

import com.macuguita.poppy_smp_tweaks.PoppySMPTweaks
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

object ModItems {
	val FIREFLY_POOP: BlockItem = registerBlockItem("firefly_poop", ModBlocks.FIREFLY_POOP)

	fun register() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register { entries ->
			entries.accept(FIREFLY_POOP)
		}
	}

	private fun registerBlockItem(name: String, block: Block): BlockItem {
		val item = Registry.register(BuiltInRegistries.ITEM, PoppySMPTweaks.id(name), BlockItem(block, Item.Properties()))
		Item.BY_BLOCK[block] = item
		return item
	}
}
