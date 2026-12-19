package com.macuguita.nugies_smp_tweaks.client.networking

import com.macuguita.nugies_smp_tweaks.client.echo.EcholocationRenderer
import com.macuguita.nugies_smp_tweaks.networking.packet.s2c.EchoPulseS2CPacket
import com.macuguita.nugies_smp_tweaks.networking.packet.s2c.SniffS2CPacket
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking

object ModPacketsS2C {
	fun register() {
		ClientPlayConnectionEvents.INIT.register { _, _ ->
			ClientPlayNetworking.registerReceiver(EchoPulseS2CPacket.PACKET_ID, EcholocationRenderer::onEchoPulse)
			ClientPlayNetworking.registerReceiver(SniffS2CPacket.PACKET_ID, EcholocationRenderer::onSniff)
		}
	}
}
