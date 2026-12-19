package com.macuguita.nugies_smp_tweaks.networking.packet.s2c

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

/** Entities the player sniffed out, to be shown in the heat-cam for [duration] ticks. */
data class SniffS2CPacket(
	val entityIds: List<Int>,
	val duration: Int
) : CustomPacketPayload {

	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = PACKET_ID

	companion object {
		val PACKET_ID = CustomPacketPayload.Type<SniffS2CPacket>(NugiesSMPTweaks.id("s2c/sniff"))

		val PACKET_CODEC: StreamCodec<ByteBuf, SniffS2CPacket> = StreamCodec.composite(
			ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), SniffS2CPacket::entityIds,
			ByteBufCodecs.VAR_INT, SniffS2CPacket::duration,
			::SniffS2CPacket
		)
	}
}
