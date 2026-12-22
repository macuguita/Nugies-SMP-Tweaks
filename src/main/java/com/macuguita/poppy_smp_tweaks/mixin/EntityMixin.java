package com.macuguita.poppy_smp_tweaks.mixin;

import com.macuguita.poppy_smp_tweaks.power.type.PreventRidingPowerType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
	private void poppy$preventRiding(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
		if (PreventRidingPowerType.doesApply((Entity) (Object) this, vehicle)) {
			cir.setReturnValue(false);
		}
	}

	// Players carrying players seat them on their shoulders, like parrots, rather than on top of their head
	@Inject(method = "getPassengerAttachmentPoint", at = @At("HEAD"), cancellable = true)
	private void poppy$shoulderSeats(Entity passenger, EntityDimensions dimensions, float scale, CallbackInfoReturnable<Vec3> cir) {
		if (!((Object) this instanceof Player carrier) || !(passenger instanceof Player)) return;

		double side = carrier.getPassengers().indexOf(passenger) == 1 ? 1.0 : -1.0;
		double out = Math.max(0.4 * carrier.getScale(), 0.25 * carrier.getScale() + passenger.getBbWidth() / 2.0);
		Vec3 seat = new Vec3(side * out, dimensions.height() * 0.75, 0.0);
		cir.setReturnValue(seat.yRot(-carrier.yBodyRot * Mth.DEG_TO_RAD));
	}
}
