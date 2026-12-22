package com.macuguita.poppy_smp_tweaks.mixin;

import com.macuguita.poppy_smp_tweaks.chat.RoleNameEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Applied after Player Roles has decorated the name
@Mixin(value = ServerPlayer.class, priority = 1100)
public class ServerPlayerMixin {
	@Inject(method = "getTabListDisplayName", at = @At("RETURN"), cancellable = true)
	private void poppy$roleNameEffects(CallbackInfoReturnable<Component> cir) {
		Component name = cir.getReturnValue();
		if (name != null) cir.setReturnValue(RoleNameEffects.apply(name));
	}
}
