package com.macuguita.nugies_smp_tweaks.client

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import com.macuguita.nugies_smp_tweaks.client.echo.EcholocationRenderer
import com.macuguita.nugies_smp_tweaks.client.input.KeyHeldClientHandler
import com.macuguita.nugies_smp_tweaks.client.light.DynamicLightHandler
import com.macuguita.nugies_smp_tweaks.client.movement.HoverClientHandler
import com.macuguita.nugies_smp_tweaks.client.networking.ModPacketsS2C
import com.macuguita.nugies_smp_tweaks.networking.packet.c2s.BurrowJumpC2SPacket
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.Minecraft

object NugiesSMPTweaksClient : ClientModInitializer {
	override fun onInitializeClient() {
		ModPacketsS2C.register()
		EcholocationRenderer.register()
		HoverClientHandler.register()
		KeyHeldClientHandler.register()
		DynamicLightHandler.register()
		NugiesSMPTweaks.isClientHoldingItem = { item ->
			Minecraft.getInstance().player?.isHolding(item) == true
		}
		NugiesSMPTweaks.onClientBurrowJump = { powerId ->
			ClientPlayNetworking.send(BurrowJumpC2SPacket(powerId))
		}
	}
}
