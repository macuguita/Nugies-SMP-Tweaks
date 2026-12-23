package com.macuguita.poppy_smp_tweaks.mixin.compat.crittersandcompanions;

import io.github.bonsaistudi0s.crittersandcompanions.common.platform.fabric.PlatformHooksImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = PlatformHooksImpl.class, remap = false)
public class PlatformHooksImplMixin {

    /**
     * Critters and Companions 2.7.1 checks for the mod id "data.trinkets", which doesn't exist,
     * so pearl necklaces do nothing in the trinket slot.
     * {@code require = 0} so the game still starts once they fix it. This mixin can be removed then.
     */
    @ModifyConstant(method = "getAdditionalEquipment", constant = @Constant(stringValue = "data.trinkets"), require = 0)
    private static String poppy_smp_tweaks$fixTrinketsModId(String original) {
        return "trinkets";
    }
}
