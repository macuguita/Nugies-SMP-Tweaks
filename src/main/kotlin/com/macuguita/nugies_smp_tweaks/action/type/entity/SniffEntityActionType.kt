package com.macuguita.nugies_smp_tweaks.action.type.entity

import com.macuguita.nugies_smp_tweaks.networking.packet.s2c.SniffS2CPacket
import com.macuguita.nugies_smp_tweaks.registry.ModEntityActionTypes
import io.github.apace100.apoli.action.ActionConfiguration
import io.github.apace100.apoli.action.context.EntityActionContext
import io.github.apace100.apoli.action.type.EntityActionType
import io.github.apace100.apoli.condition.BiEntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import java.util.Optional

/**
 * Entity action: marks every living entity within [radius] (and matching [biEntityCondition]) so the acting player
 * sees them in the echolocation heat-cam for [duration] ticks. Nobody else sees anything (no glowing effect).
 */
class SniffEntityActionType(
	private val radius: Double,
	private val duration: Int,
	private val biEntityCondition: Optional<BiEntityCondition>
) : EntityActionType() {

	override fun accept(context: EntityActionContext) {
		val player = context.entity() as? ServerPlayer ?: return
		val radiusSqr = radius * radius
		val ids = player.level().getEntitiesOfClass(LivingEntity::class.java, player.boundingBox.inflate(radius)) { entity ->
			entity !== player &&
				entity.isAlive &&
				entity.distanceToSqr(player) <= radiusSqr &&
				biEntityCondition.orElse(null)?.test(player, entity) != false
		}.map { it.id }
		ServerPlayNetworking.send(player, SniffS2CPacket(ids, duration))
	}

	override fun getConfig(): ActionConfiguration<*> = ModEntityActionTypes.SNIFF

	companion object {
		const val DEFAULT_RADIUS = 48.0
		const val DEFAULT_DURATION = 200

		val DATA_FACTORY: TypedDataObjectFactory<SniffEntityActionType> = TypedDataObjectFactory.simple(
			SerializableData()
				.add("radius", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_RADIUS)
				.add("duration", SerializableDataTypes.POSITIVE_INT, DEFAULT_DURATION)
				.add("bientity_condition", BiEntityCondition.DATA_TYPE.optional(), Optional.empty()),
			{ data ->
				SniffEntityActionType(
					data.get("radius"),
					data.get("duration"),
					data.get("bientity_condition")
				)
			},
			{ action, serializableData ->
				serializableData.instance()
					.set("radius", action.radius)
					.set("duration", action.duration)
					.set("bientity_condition", action.biEntityCondition)
			}
		)
	}
}
