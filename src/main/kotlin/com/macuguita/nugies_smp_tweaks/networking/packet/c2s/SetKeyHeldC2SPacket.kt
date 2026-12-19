package com.macuguita.nugies_smp_tweaks.networking.packet.c2s

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation

/** Notifies the server when a client presses or releases a key bound to a [com.macuguita.nugies_smp_tweaks.power.type.KeyHeldPowerType]. */
data class SetKeyHeldC2SPacket(
	val powerId: ResourceLocation,
	val held: Boolean
) : CustomPacketPayload {

	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = PACKET_ID

	companion object {
		val PACKET_ID = CustomPacketPayload.Type<SetKeyHeldC2SPacket>(NugiesSMPTweaks.id("c2s/set_key_held"))

		val PACKET_CODEC: StreamCodec<ByteBuf, SetKeyHeldC2SPacket> = StreamCodec.composite(
			ResourceLocation.STREAM_CODEC, SetKeyHeldC2SPacket::powerId,
			ByteBufCodecs.BOOL, SetKeyHeldC2SPacket::held,
			::SetKeyHeldC2SPacket
		)
	}
}
