package com.macuguita.nugies_smp_tweaks.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.macuguita.nugies_smp_tweaks.client.echo.EcholocationRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
	/**
	 * While echolocating, keep the raw entity silhouette (instead of vanilla's outline post chain)
	 * so the echolocation shader can render it as a heat-cam.
	 */
	@WrapWithCondition(
		method = "renderLevel",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;process(F)V", ordinal = 0)
	)
	private boolean nugies$keepRawSilhouette(PostChain chain, float partialTick) {
		return !EcholocationRenderer.getActive();
	}

	@Inject(method = "doEntityOutline", at = @At("HEAD"), cancellable = true)
	private void nugies$skipVanillaOutline(CallbackInfo ci) {
		if (EcholocationRenderer.getActive()) ci.cancel();
	}
}
