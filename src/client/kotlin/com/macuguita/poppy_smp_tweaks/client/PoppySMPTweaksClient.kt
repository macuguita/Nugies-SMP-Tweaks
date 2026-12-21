package com.macuguita.poppy_smp_tweaks.client

import com.macuguita.poppy_smp_tweaks.PoppySMPTweaks
import com.macuguita.poppy_smp_tweaks.client.echo.EcholocationRenderer
import com.macuguita.poppy_smp_tweaks.client.input.KeyHeldClientHandler
import com.macuguita.poppy_smp_tweaks.client.light.DynamicLightHandler
import com.macuguita.poppy_smp_tweaks.client.movement.HoverClientHandler
import com.macuguita.poppy_smp_tweaks.client.networking.ModPacketsS2C
import com.macuguita.poppy_smp_tweaks.networking.packet.c2s.BurrowJumpC2SPacket
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.Minecraft

object PoppySMPTweaksClient : ClientModInitializer {
	override fun onInitializeClient() {
		ModPacketsS2C.register()
		EcholocationRenderer.register()
		HoverClientHandler.register()
		KeyHeldClientHandler.register()
		DynamicLightHandler.register()
		PoppySMPTweaks.isClientHoldingItem = { item ->
			Minecraft.getInstance().player?.isHolding(item) == true
		}
		PoppySMPTweaks.onClientBurrowJump = { powerId ->
			ClientPlayNetworking.send(BurrowJumpC2SPacket(powerId))
		}
	}
}
