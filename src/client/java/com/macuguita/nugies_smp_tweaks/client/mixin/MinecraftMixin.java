package com.macuguita.nugies_smp_tweaks.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.macuguita.nugies_smp_tweaks.client.echo.EcholocationRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@ModifyReturnValue(method = "shouldEntityAppearGlowing", at = @At("RETURN"))
	private boolean nugies$heardEntitiesGlow(boolean original, Entity entity) {
		return original || EcholocationRenderer.isDetected(entity);
	}
}
