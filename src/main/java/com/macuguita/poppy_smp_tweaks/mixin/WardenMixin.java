package com.macuguita.poppy_smp_tweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.macuguita.poppy_smp_tweaks.power.type.PreventMobTargetPowerType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Warden.class)
public class WardenMixin {
	/**
	 * Wardens don't use LivingEntity.canAttack for their targeting (anger, vibrations and sensors all go through
	 * canTargetEntity), so prevent_mob_target has to hook it directly.
	 */
	@ModifyReturnValue(method = "canTargetEntity", at = @At("RETURN"))
	private boolean poppy$preventWardenTarget(boolean original, Entity entity) {
		return original && !(entity instanceof LivingEntity living
			&& PreventMobTargetPowerType.shouldIgnore((LivingEntity) (Object) this, living));
	}
}
