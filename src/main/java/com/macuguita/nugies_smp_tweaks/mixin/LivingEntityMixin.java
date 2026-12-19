package com.macuguita.nugies_smp_tweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.macuguita.nugies_smp_tweaks.power.type.BurrowPowerType;
import com.macuguita.nugies_smp_tweaks.power.type.PreventMobTargetPowerType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@ModifyReturnValue(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("RETURN"))
	private boolean nugies$preventMobTarget(boolean original, LivingEntity target) {
		return original && !PreventMobTargetPowerType.shouldIgnore((LivingEntity) (Object) this, target);
	}

	@Inject(method = "jumpFromGround", at = @At("TAIL"))
	private void nugies$burrowEmergeHop(CallbackInfo ci) {
		BurrowPowerType.onJump((LivingEntity) (Object) this);
	}

	@Inject(method = "hurt", at = @At("RETURN"))
	private void nugies$burrowDamageInterrupt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue()) {
			BurrowPowerType.onDamageTaken((LivingEntity) (Object) this);
		}
	}
}
