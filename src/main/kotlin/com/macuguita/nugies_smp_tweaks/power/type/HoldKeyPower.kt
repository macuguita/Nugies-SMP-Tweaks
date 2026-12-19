package com.macuguita.nugies_smp_tweaks.power.type

import io.github.apace100.apoli.util.keybinding.KeyBindingReference

/** Shared contract for powers whose activation tracks whether a bound key is currently held down. */
interface HoldKeyPower {
	val key: KeyBindingReference
	var held: Boolean
}
