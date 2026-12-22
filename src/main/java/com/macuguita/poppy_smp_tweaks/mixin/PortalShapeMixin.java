package com.macuguita.poppy_smp_tweaks.mixin;

import com.macuguita.poppy_smp_tweaks.PoppySMPTweaks;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PortalShape.class)
public class PortalShapeMixin {

    @Inject(method = "createPortalBlocks", at = @At("HEAD"), cancellable = true)
    void poppy_smp_tweaks$disableNetherPortal(CallbackInfo ci) {
        if (!PoppySMPTweaks.getCONFIG().isNetherEnabled())
            ci.cancel();
    }
}
