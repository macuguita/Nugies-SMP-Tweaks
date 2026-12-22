package com.macuguita.poppy_smp_tweaks.mixin;

import com.macuguita.poppy_smp_tweaks.chat.RoleNameEffects;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ChatType.class)
public class ChatTypeMixin {
	@ModifyArg(
			method = "bind(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/ChatType$Bound;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/ChatType;bind(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/ChatType$Bound;"),
			index = 2
	)
	private static Component poppy$roleNameEffects(Component name) {
		return RoleNameEffects.apply(name);
	}
}
