package com.macuguita.poppy_smp_tweaks.chat;

import com.macuguita.assembler_core.api.text.TextEffect;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

/**
 * Gives a player's name the text effects of the role tag in front of it.
 * <p>
 * Player Roles builds a decorated name as {@code [prefix, name]} and can only give the name colors and formatting.
 */
public final class RoleNameEffects {
	private RoleNameEffects() {
	}

	public static Component apply(Component decorated) {
		List<Component> parts = decorated.getSiblings();
		if (parts.size() < 2) return decorated;

		List<TextEffect> effects = find(parts.get(0));
		if (effects.isEmpty()) return decorated;

		MutableComponent result = decorated.copy();
		MutableComponent name = parts.get(1).copy();
		name.setStyle(TextEffect.apply(name.getStyle(), effects.toArray(TextEffect[]::new)));
		result.getSiblings().set(1, name);
		return result;
	}

	private static List<TextEffect> find(Component component) {
		List<TextEffect> effects = TextEffect.effectsOf(component.getStyle());
		if (!effects.isEmpty()) return effects;

		for (Component sibling : component.getSiblings()) {
			effects = find(sibling);
			if (!effects.isEmpty()) return effects;
		}
		return effects;
	}
}
