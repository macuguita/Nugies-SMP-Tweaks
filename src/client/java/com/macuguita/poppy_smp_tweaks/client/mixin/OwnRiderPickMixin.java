package com.macuguita.poppy_smp_tweaks.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class OwnRiderPickMixin {
	// Whoever is riding you must not catch your clicks
	@Inject(method = "isPickable", at = @At("HEAD"), cancellable = true)
	private void poppy$skipOwnRiders(CallbackInfoReturnable<Boolean> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		Minecraft client = Minecraft.getInstance();
		if (self.level().isClientSide && client.player != null && self.getVehicle() == client.player) {
			cir.setReturnValue(false);
		}
	}
}
