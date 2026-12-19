package com.macuguita.nugies_smp_tweaks.networking.packet.c2s

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation

/** Notifies the server that the player jumped out of a [com.macuguita.nugies_smp_tweaks.power.type.BurrowPowerType]. */
data class BurrowJumpC2SPacket(
	val powerId: ResourceLocation
) : CustomPacketPayload {

	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = PACKET_ID

	companion object {
		val PACKET_ID = CustomPacketPayload.Type<BurrowJumpC2SPacket>(NugiesSMPTweaks.id("c2s/burrow_jump"))

		val PACKET_CODEC: StreamCodec<ByteBuf, BurrowJumpC2SPacket> = StreamCodec.composite(
			ResourceLocation.STREAM_CODEC, BurrowJumpC2SPacket::powerId,
			::BurrowJumpC2SPacket
		)
	}
}
