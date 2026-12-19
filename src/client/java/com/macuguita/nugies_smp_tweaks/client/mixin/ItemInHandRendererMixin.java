package com.macuguita.nugies_smp_tweaks.client.mixin;

import com.macuguita.nugies_smp_tweaks.power.type.BurrowPowerType;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.apace100.apoli.component.PowerHolderComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
	@Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
	private void nugies$hideHandsWhileBurrowed(
		float partialTicks,
		PoseStack poseStack,
		MultiBufferSource.BufferSource bufferSource,
		LocalPlayer player,
		int combinedLight,
		CallbackInfo ci
	) {
		if (PowerHolderComponent.hasPowerType(player, BurrowPowerType.class)) {
			ci.cancel();
		}
	}
}
