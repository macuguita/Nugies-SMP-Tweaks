package com.macuguita.nugies_smp_tweaks

import com.macuguita.nugies_smp_tweaks.mechanic.EcholocationHandler
import com.macuguita.nugies_smp_tweaks.mechanic.GulpTracker
import com.macuguita.nugies_smp_tweaks.networking.ModPackets
import com.macuguita.nugies_smp_tweaks.networking.ModPacketsC2S
import com.macuguita.nugies_smp_tweaks.registry.ModBlocks
import com.macuguita.nugies_smp_tweaks.registry.ModEntityActionTypes
import com.macuguita.nugies_smp_tweaks.registry.ModEntityConditionTypes
import com.macuguita.nugies_smp_tweaks.registry.ModItems
import com.macuguita.nugies_smp_tweaks.registry.ModPowerTypes
import net.fabricmc.api.ModInitializer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.entity.BedBlockEntity
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object NugiesSMPTweaks : ModInitializer {
	const val MOD_ID: String = "nugies_smp_tweaks"
	val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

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
		EcholocationHandler.register()
		GulpTracker.register()
	}

	fun id(path: String): ResourceLocation =
		ResourceLocation.fromNamespaceAndPath(MOD_ID, path)
}
