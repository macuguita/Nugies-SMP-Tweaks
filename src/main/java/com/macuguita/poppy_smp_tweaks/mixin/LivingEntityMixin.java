package com.macuguita.poppy_smp_tweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.macuguita.poppy_smp_tweaks.power.type.BurrowPowerType;
import com.macuguita.poppy_smp_tweaks.power.type.HitboxWidthPowerType;
import com.macuguita.poppy_smp_tweaks.power.type.PreventMobTargetPowerType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@ModifyReturnValue(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("RETURN"))
	private boolean poppy$preventMobTarget(boolean original, LivingEntity target) {
		return original && !PreventMobTargetPowerType.shouldIgnore((LivingEntity) (Object) this, target);
	}

	@ModifyReturnValue(method = "getDimensions", at = @At("RETURN"))
	private EntityDimensions poppy$hitboxWidth(EntityDimensions original) {
		return (Object) this instanceof Player player ? HitboxWidthPowerType.apply(player, original) : original;
	}

	@Inject(method = "jumpFromGround", at = @At("TAIL"))
	private void poppy$burrowEmergeHop(CallbackInfo ci) {
		BurrowPowerType.onJump((LivingEntity) (Object) this);
	}

	// Diving lands without fall damage, as in Splatoon
	@Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
	private void poppy$burrowNoFallDamage(float fallDistance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		if (BurrowPowerType.isBurrowed((LivingEntity) (Object) this)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "hurt", at = @At("RETURN"))
	private void poppy$burrowDamageInterrupt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue()) {
			BurrowPowerType.onDamageTaken((LivingEntity) (Object) this);
		}
	}
}
