package com.macuguita.nugies_smp_tweaks.client.input

import com.macuguita.nugies_smp_tweaks.networking.packet.c2s.SetKeyHeldC2SPacket
import com.macuguita.nugies_smp_tweaks.power.type.HoldKeyPower
import io.github.apace100.apoli.component.PowerHolderComponent
import io.github.apace100.apoli.power.type.PowerType
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.resources.ResourceLocation

/** Tracks local hold state for [HoldKeyPower] powers and syncs changes to the server. */
object KeyHeldClientHandler {
	private val sentStates = HashMap<ResourceLocation, Boolean>()

	fun register() {
		ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> sentStates.clear() }
		ClientTickEvents.END_CLIENT_TICK.register { mc ->
			val player = mc.player
			if (player == null) {
				sentStates.clear()
				return@register
			}
			val powers = PowerHolderComponent.getPowerTypes(player, PowerType::class.java, true)
				.filter { it is HoldKeyPower }
			if (powers.isEmpty()) {
				sentStates.clear()
				return@register
			}
			val activeIds = powers.mapTo(HashSet(powers.size)) { it.power.id }
			sentStates.keys.retainAll(activeIds)

			for (powerType in powers) {
				val holdKey = powerType as HoldKeyPower
				val id = powerType.power.id
				val pressed = mc.screen == null && holdKey.key.asKeyBinding().orElse(null)?.isDown == true
				if (sentStates[id] != pressed) {
					sentStates[id] = pressed
					holdKey.held = pressed
					ClientPlayNetworking.send(SetKeyHeldC2SPacket(id, pressed))
				}
			}
		}
	}
}
