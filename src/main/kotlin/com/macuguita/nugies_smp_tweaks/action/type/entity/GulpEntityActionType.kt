package com.macuguita.nugies_smp_tweaks.action.type.entity

import com.macuguita.nugies_smp_tweaks.mechanic.GulpTracker
import com.macuguita.nugies_smp_tweaks.registry.ModEntityActionTypes
import io.github.apace100.apoli.action.ActionConfiguration
import io.github.apace100.apoli.action.context.EntityActionContext
import io.github.apace100.apoli.action.type.EntityActionType
import io.github.apace100.apoli.condition.BiEntityCondition
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.calio.data.SerializableData
import io.github.apace100.calio.data.SerializableDataTypes
import net.minecraft.server.level.ServerPlayer
import java.util.Optional

/** Sucks nearby items and sea creatures towards the player and swallows prey that reaches them. */
class GulpEntityActionType(
	val radius: Double,
	val duration: Int,
	val eatReach: Double,
	val pullSpeed: Double,
	val biEntityCondition: Optional<BiEntityCondition>
) : EntityActionType() {

	override fun accept(context: EntityActionContext) {
		(context.entity() as? ServerPlayer)?.let { GulpTracker.startGulp(it, this) }
	}

	override fun getConfig(): ActionConfiguration<*> = ModEntityActionTypes.GULP

	companion object {
		const val DEFAULT_RADIUS = 4.0
		const val DEFAULT_DURATION = 40
		const val DEFAULT_EAT_REACH = 1.0
		const val DEFAULT_PULL_SPEED = 0.9

		val DATA_FACTORY: TypedDataObjectFactory<GulpEntityActionType> = TypedDataObjectFactory.simple(
			SerializableData()
				.add("radius", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_RADIUS)
				.add("duration", SerializableDataTypes.POSITIVE_INT, DEFAULT_DURATION)
				.add("eat_reach", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_EAT_REACH)
				.add("pull_speed", SerializableDataTypes.POSITIVE_DOUBLE, DEFAULT_PULL_SPEED)
				.add("bientity_condition", BiEntityCondition.DATA_TYPE.optional(), Optional.empty()),
			{ data ->
				GulpEntityActionType(
					data.get("radius"),
					data.get("duration"),
					data.get("eat_reach"),
					data.get("pull_speed"),
					data.get("bientity_condition")
				)
			},
			{ action, serializableData ->
				serializableData.instance()
					.set("radius", action.radius)
					.set("duration", action.duration)
					.set("eat_reach", action.eatReach)
					.set("pull_speed", action.pullSpeed)
					.set("bientity_condition", action.biEntityCondition)
			}
		)
	}
}
