package com.macuguita.poppy_smp_tweaks

import com.macuguita.assembler_core.api.config.AssemblerConfigs
import com.macuguita.poppy_smp_tweaks.mechanic.GulpTracker
import com.macuguita.poppy_smp_tweaks.networking.ModPackets
import com.macuguita.poppy_smp_tweaks.networking.ModPacketsC2S
import com.macuguita.poppy_smp_tweaks.registry.ModBlocks
import com.macuguita.poppy_smp_tweaks.registry.ModEntityActionTypes
import com.macuguita.poppy_smp_tweaks.registry.ModEntityConditionTypes
import com.macuguita.poppy_smp_tweaks.registry.ModItems
import com.macuguita.poppy_smp_tweaks.registry.ModPowerTypes
import net.fabricmc.api.ModInitializer
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.entity.BedBlockEntity
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object PoppySMPTweaks : ModInitializer {
	const val MOD_ID: String = "poppy_smp_tweaks"
	val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)
	@JvmStatic
	val CONFIG =
		AssemblerConfigs.register(FabricLoader.getInstance().configDir, MOD_ID, ::PoppySMPTweaksConfig).get()

	/** Set by the client entrypoint so server-safe block code can query what the local player holds. */
	var isClientHoldingItem: (Item) -> Boolean = { false }

	/** Set by the client entrypoint so LivingEntityMixin can send emerge-hop notifications without importing client code. */
	var onClientBurrowJump: (ResourceLocation) -> Unit = {}

	override fun onInitialize() {
		ModBlocks.register()
		ModItems.register()

		ModPowerTypes.register()
		ModEntityActionTypes.register()
		ModEntityConditionTypes.register()

		ModPackets.register()
		ModPacketsC2S.register()
		GulpTracker.register()
	}

	fun id(path: String): ResourceLocation =
		ResourceLocation.fromNamespaceAndPath(MOD_ID, path)
}
