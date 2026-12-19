package com.macuguita.nugies_smp_tweaks.networking

import com.macuguita.nugies_smp_tweaks.networking.packet.c2s.BurrowJumpC2SPacket
import com.macuguita.nugies_smp_tweaks.networking.packet.c2s.SetKeyHeldC2SPacket
import com.macuguita.nugies_smp_tweaks.networking.packet.s2c.EchoPulseS2CPacket
import com.macuguita.nugies_smp_tweaks.networking.packet.s2c.SniffS2CPacket
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry

object ModPackets {
	fun register() {
		PayloadTypeRegistry.playS2C().register(EchoPulseS2CPacket.PACKET_ID, EchoPulseS2CPacket.PACKET_CODEC)
		PayloadTypeRegistry.playS2C().register(SniffS2CPacket.PACKET_ID, SniffS2CPacket.PACKET_CODEC)

		PayloadTypeRegistry.playC2S().register(SetKeyHeldC2SPacket.PACKET_ID, SetKeyHeldC2SPacket.PACKET_CODEC)
		PayloadTypeRegistry.playC2S().register(BurrowJumpC2SPacket.PACKET_ID, BurrowJumpC2SPacket.PACKET_CODEC)
	}
}
