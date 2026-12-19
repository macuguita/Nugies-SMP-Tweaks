package com.macuguita.nugies_smp_tweaks.client.movement

import com.macuguita.nugies_smp_tweaks.power.type.HoverPowerType
import io.github.apace100.apoli.component.PowerHolderComponent
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.world.phys.Vec3

/** Hold jump in mid-air to drift upwards. Player movement is client side, so this lives here. */
object HoverClientHandler {
	private var usedTicks = 0

	fun register() {
		ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> usedTicks = 0 }
		ClientTickEvents.END_CLIENT_TICK.register { mc ->
			val player = mc.player
			if (player == null || player.onGround() || player.isInWater) {
				usedTicks = 0
				return@register
			}
			val powers = PowerHolderComponent.getPowerTypes(player, HoverPowerType::class.java)
			if (powers.isEmpty()) {
				usedTicks = 0
				return@register
			}
			val maxTicks = powers.maxOf { it.maxTicks }
			val riseSpeed = powers.maxOf { it.riseSpeed }
			val velocity = player.deltaMovement
			// Only takes over once a normal jump has run out of speed.
			if (!mc.options.keyJump.isDown || velocity.y >= riseSpeed || usedTicks >= maxTicks ||
				player.abilities.flying || player.isPassenger || player.isFallFlying || player.onClimbable()
			) {
				return@register
			}
			usedTicks++
			player.deltaMovement = Vec3(velocity.x, riseSpeed, velocity.z)
		}
	}
}
