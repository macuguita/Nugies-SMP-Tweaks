package com.macuguita.nugies_smp_tweaks.client.light

import com.macuguita.nugies_smp_tweaks.power.type.DynamicLightPowerType
import io.github.apace100.apoli.component.PowerHolderComponent
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.LightLayer
import java.util.UUID
import kotlin.math.max

/** Decides which players are currently lit up. Kept free of LambDynamicLights so it loads without it. */
object DynamicLightHandler {
	private class Glow(var age: Int, var light: Int)

	private val glowing = HashMap<UUID, Glow>()

	fun luminance(player: Player): Int = glowing[player.uuid]?.light ?: 0

	fun register() {
		ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> glowing.clear() }
		ClientTickEvents.END_CLIENT_TICK.register { mc ->
			val level = mc.level ?: return@register
			if (mc.isPaused) return@register
			glowing.keys.retainAll(level.players().mapTo(HashSet()) { it.uuid })
			for (player in level.players()) {
				val powers = PowerHolderComponent.getPowerTypes(player, DynamicLightPowerType::class.java)
				if (powers.isEmpty() || player.isSpectator || player.isInvisible) {
					glowing.remove(player.uuid)
					continue
				}
				val ambient = brightness(level, BlockPos.containing(player.eyePosition))
				val current = glowing[player.uuid]
				// One level of slack so standing on the threshold doesn't keep re-triggering the burst.
				val slack = if (current != null) 1 else 0
				val lit = powers.filter { ambient <= it.maxAmbientLight + slack }
				if (lit.isEmpty()) {
					glowing.remove(player.uuid)
					continue
				}
				val glow = current ?: Glow(0, 0).also { glowing[player.uuid] = it }
				glow.light = lit.maxOf { if (glow.age < it.burstTicks) it.burstLightLevel else it.lightLevel }.coerceIn(0, 15)
				for (power in lit) {
					val particle = power.particle.orElse(null) ?: continue
					if (glow.age == 0 && power.burstTicks > 0) sparkle(level, player, particle, 20, 0.6)
					if (player.tickCount % 8 == 0) sparkle(level, player, particle, 1, 0.25)
				}
				glow.age++
			}
		}
	}

	private fun sparkle(level: ClientLevel, player: Player, particle: ParticleOptions, count: Int, spread: Double) {
		val random = level.random
		repeat(count) {
			level.addParticle(
				particle,
				player.x + (random.nextDouble() - 0.5) * spread * 2,
				player.y + player.bbHeight / 2 + (random.nextDouble() - 0.5) * spread,
				player.z + (random.nextDouble() - 0.5) * spread * 2,
				0.0, 0.0, 0.0
			)
		}
	}

	// The client doesn't keep Level.skyDarken up to date, so this repeats Level.updateSkyBrightness.
	private fun brightness(level: ClientLevel, pos: BlockPos): Int {
		val rain = 1.0 - level.getRainLevel(1f) * 5.0 / 16.0
		val thunder = 1.0 - level.getThunderLevel(1f) * 5.0 / 16.0
		val sun = 0.5 + 2.0 * Mth.clamp(Mth.cos(level.getTimeOfDay(1f) * Mth.TWO_PI).toDouble(), -0.25, 0.25)
		val skyDarken = ((1.0 - sun * rain * thunder) * 11.0).toInt()
		return max(
			level.getBrightness(LightLayer.BLOCK, pos),
			level.getBrightness(LightLayer.SKY, pos) - skyDarken
		)
	}
}
