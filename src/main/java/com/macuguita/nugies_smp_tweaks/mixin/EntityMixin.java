package com.macuguita.nugies_smp_tweaks.mixin;

import com.macuguita.nugies_smp_tweaks.power.type.PreventRidingPowerType;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
	private void nugies$preventRiding(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
		if (PreventRidingPowerType.doesApply((Entity) (Object) this, vehicle)) {
			cir.setReturnValue(false);
		}
	}
}
