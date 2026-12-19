package com.macuguita.nugies_smp_tweaks.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.macuguita.nugies_smp_tweaks.power.type.BurrowPowerType;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.apace100.apoli.component.PowerHolderComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
	/** Hide all third-person feature layers (held items, armor, capes, elytra, stuck arrows, etc.) while burrowed. */
	@WrapWithCondition(
		method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/Entity;FFFFFF)V"
		)
	)
	private boolean nugies$hideFeaturesWhileBurrowed(
		RenderLayer<?, ?> layer,
		PoseStack poseStack,
		MultiBufferSource bufferSource,
		int packedLight,
		Entity entity,
		float limbSwing,
		float limbSwingAmount,
		float partialTicks,
		float ageInTicks,
		float netHeadYaw,
		float headPitch
	) {
		return !PowerHolderComponent.hasPowerType(entity, BurrowPowerType.class);
	}
}
