package com.macuguita.nugies_smp_tweaks.client.light

import com.macuguita.nugies_smp_tweaks.NugiesSMPTweaks
import dev.lambdaurora.lambdynlights.api.DynamicLightsContext
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer
import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player

/** Only loaded by LambDynamicLights, through the `lambdynlights:initializer` entrypoint. */
object PlayerDynamicLights : DynamicLightsInitializer {
	private object PowerLuminance : EntityLuminance {
		val TYPE: EntityLuminance.Type by lazy {
			EntityLuminance.Type.registerSimple(NugiesSMPTweaks.id("dynamic_light"), this)
		}

		override fun type(): EntityLuminance.Type = TYPE

		override fun getLuminance(itemLightSourceManager: ItemLightSourceManager, entity: Entity): Int =
			if (entity is Player) DynamicLightHandler.luminance(entity) else 0
	}

	override fun onInitializeDynamicLights(context: DynamicLightsContext) {
		PowerLuminance.TYPE
		context.entityLightSourceManager().onRegisterEvent().register { it.register(EntityType.PLAYER, PowerLuminance) }
	}

	@Deprecated("Required by the interface, the context overload above is the one in use.")
	override fun onInitializeDynamicLights(itemLightSourceManager: ItemLightSourceManager) = Unit
}
