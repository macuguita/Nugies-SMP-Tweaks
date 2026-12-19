package com.macuguita.nugies_smp_tweaks.networking

import com.macuguita.nugies_smp_tweaks.networking.packet.c2s.BurrowJumpC2SPacket
import com.macuguita.nugies_smp_tweaks.networking.packet.c2s.SetKeyHeldC2SPacket
import com.macuguita.nugies_smp_tweaks.power.type.BurrowPowerType
import com.macuguita.nugies_smp_tweaks.power.type.HoldKeyPower
import io.github.apace100.apoli.component.PowerHolderComponent
import io.github.apace100.apoli.power.PowerManager
import io.github.apace100.apoli.power.type.PowerType
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking

object ModPacketsC2S {
	fun register() {
		ServerPlayConnectionEvents.INIT.register { handler, _ ->
			ServerPlayNetworking.registerReceiver(handler, SetKeyHeldC2SPacket.PACKET_ID, ::onSetKeyHeld)
			ServerPlayNetworking.registerReceiver(handler, BurrowJumpC2SPacket.PACKET_ID, ::onBurrowJump)
		}
		ServerPlayConnectionEvents.DISCONNECT.register { handler, _ ->
			PowerHolderComponent.getPowerTypes(handler.player, PowerType::class.java, true).forEach { power ->
				if (power is BurrowPowerType) {
					power.onDisconnect()
				} else if (power is HoldKeyPower) {
					power.held = false
				}
			}
		}
	}

	private fun onSetKeyHeld(payload: SetKeyHeldC2SPacket, context: ServerPlayNetworking.Context) {
		val player = context.player()
		val component = PowerHolderComponent.getOptional(player).orElse(null) ?: return
		val power = PowerManager.getOptional(payload.powerId).orElse(null) ?: return
		val powerType = component.getPowerType(power) as? HoldKeyPower ?: return
		if (powerType.held != payload.held) {
			powerType.held = payload.held
			PowerHolderComponent.syncPower(player, power)
		}
	}

	private fun onBurrowJump(payload: BurrowJumpC2SPacket, context: ServerPlayNetworking.Context) {
		val player = context.player()
		val component = PowerHolderComponent.getOptional(player).orElse(null) ?: return
		val power = PowerManager.getOptional(payload.powerId).orElse(null) ?: return
		val powerType = component.getPowerType(power) as? BurrowPowerType ?: return
		powerType.handleEmergeHop()
	}
}
