package com.macuguita.nugies_smp_tweaks.mechanic

import com.macuguita.nugies_smp_tweaks.networking.packet.s2c.EchoPulseS2CPacket
import com.macuguita.nugies_smp_tweaks.power.type.EcholocationPowerType
import io.github.apace100.apoli.component.PowerHolderComponent
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.GameEventTags
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem
import net.minecraft.world.phys.Vec3
import java.util.UUID

/**
 * Mirrors what a warden listens to: game events tagged as vibrations within the player's echolocation range.
 * Wool occlusion isn't checked yet.
 */
object EcholocationHandler {
	private val lastClickTicks = HashMap<UUID, Int>()

	fun register() {
		ServerPlayConnectionEvents.DISCONNECT.register { handler, _ ->
			lastClickTicks.remove(handler.player.uuid)
		}
		ServerLifecycleEvents.SERVER_STOPPED.register {
			lastClickTicks.clear()
		}
	}

	@JvmStatic
	fun onGameEvent(level: ServerLevel, event: Holder<GameEvent>, pos: Vec3, context: GameEvent.Context) {
		if (!event.`is`(GameEventTags.VIBRATIONS)) return
		val source = context.sourceEntity()
		if (source != null && source.dampensVibrations()) return

		for (player in level.players()) {
			if (player === source || player.isSpectator) continue
			val power = PowerHolderComponent.getPowerTypes(player, EcholocationPowerType::class.java).firstOrNull() ?: continue
			val dist = player.position().distanceTo(pos)
			if (dist > power.range) continue

			// Tendril clicks, like a warden hearing something (only you hear it, throttled by clickCooldown).
			val last = lastClickTicks[player.uuid]
			if (last == null || player.tickCount - last >= power.clickCooldown || player.tickCount < last) {
				lastClickTicks[player.uuid] = player.tickCount
				player.playNotifySound(SoundEvents.WARDEN_TENDRIL_CLICKS, SoundSource.PLAYERS, 0.6f, 1.0f)
			}

			val strength = (1.0 - dist / power.range).toFloat()
			ServerPlayNetworking.send(
				player,
				EchoPulseS2CPacket(
					pos.x,
					pos.y,
					pos.z,
					strength,
					VibrationSystem.getGameEventFrequency(event),
					source?.id ?: -1
				)
			)
		}
	}
}
