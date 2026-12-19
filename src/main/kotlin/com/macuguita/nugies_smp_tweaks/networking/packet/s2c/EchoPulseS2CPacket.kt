package com.macuguita.nugies_smp_tweaks.networking.packet.s2c

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

/** A vibration the echolocating player heard: position, strength (0..1), vanilla vibration frequency (1..15), and source entity ID (-1 if none). */
data class EchoPulseS2CPacket(
	val x: Double,
	val y: Double,
	val z: Double,
	val strength: Float,
	val frequency: Int,
	val entityId: Int
) : CustomPacketPayload {

	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = PACKET_ID

	companion object {
		val PACKET_ID = CustomPacketPayload.Type<EchoPulseS2CPacket>(NugiesSMPTweaks.id("s2c/echo_pulse"))

		val PACKET_CODEC: StreamCodec<ByteBuf, EchoPulseS2CPacket> = StreamCodec.composite(
			ByteBufCodecs.DOUBLE, EchoPulseS2CPacket::x,
			ByteBufCodecs.DOUBLE, EchoPulseS2CPacket::y,
			ByteBufCodecs.DOUBLE, EchoPulseS2CPacket::z,
			ByteBufCodecs.FLOAT, EchoPulseS2CPacket::strength,
			ByteBufCodecs.VAR_INT, EchoPulseS2CPacket::frequency,
			ByteBufCodecs.VAR_INT, EchoPulseS2CPacket::entityId,
			::EchoPulseS2CPacket
		)
	}
}
