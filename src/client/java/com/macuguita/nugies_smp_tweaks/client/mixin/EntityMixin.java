package com.macuguita.nugies_smp_tweaks.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.macuguita.nugies_smp_tweaks.client.echo.EcholocationRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class EntityMixin {
	/** The silhouette colour's brightness encodes how recently the entity was heard or sniffed. */
	@ModifyReturnValue(method = "getTeamColor", at = @At("RETURN"))
	private int nugies$heatColor(int original) {
		int color = EcholocationRenderer.getHeatColor((Entity) (Object) this);
		return color != 0 ? color : original;
	}
}
