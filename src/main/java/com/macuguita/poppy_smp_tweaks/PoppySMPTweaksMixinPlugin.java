package com.macuguita.poppy_smp_tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Mixins in {@code mixin.compat.<mod id>} only load when that mod is present.
 */
public class PoppySMPTweaksMixinPlugin implements IMixinConfigPlugin {

    private String compatPackage;

    @Override
    public void onLoad(String mixinPackage) {
        compatPackage = mixinPackage + ".compat.";
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!mixinClassName.startsWith(compatPackage)) {
            return true;
        }

        String modId = mixinClassName.substring(compatPackage.length()).split("\\.", 2)[0];
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
