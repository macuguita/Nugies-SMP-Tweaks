package com.macuguita.nugies_smp_tweaks.power.type

import com.macuguita.nugies_smp_tweaks.registry.ModPowerTypes
import io.github.apace100.apoli.condition.EntityCondition
import io.github.apace100.apoli.data.ApoliDataTypes
import io.github.apace100.apoli.data.TypedDataObjectFactory
import io.github.apace100.apoli.power.PowerConfiguration
import io.github.apace100.apoli.power.type.PowerType
import io.github.apace100.apoli.util.keybinding.KeyBindingReference
import io.github.apace100.calio.data.SerializableData
import net.minecraft.nbt.ByteTag
import net.minecraft.nbt.Tag
import java.util.Optional

/**
 * Hold-to-activate counterpart to Apoli's toggle power.
 * Active only while the bound [key] is held down and the optional entity condition passes.
 */
class KeyHeldPowerType(
	override val key: KeyBindingReference,
	condition: Optional<EntityCondition>
) : PowerType(condition), HoldKeyPower {

	override var held: Boolean = false

	override fun getConfig(): PowerConfiguration<*> = ModPowerTypes.KEY_HELD

	override fun isActive(): Boolean = held && super.isActive()

	override fun onLost() {
		held = false
	}

	override fun onRemoved() {
		held = false
	}

	override fun toTag(): Tag = ByteTag.valueOf(held)

	override fun fromTag(tag: Tag) {
		if (tag is ByteTag) {
			held = tag.asByte > 0
		}
	}

	companion object {
		val DATA_FACTORY: TypedDataObjectFactory<KeyHeldPowerType> = createConditionedDataFactory(
			SerializableData()
				.add("key", ApoliDataTypes.BACKWARDS_COMPATIBLE_KEY, KeyBindingReference.NONE),
			{ data, condition ->
				KeyHeldPowerType(data.get("key"), condition)
			},
			{ powerType, serializableData ->
				serializableData.instance()
					.set("key", powerType.key)
			}
		)
	}
}
