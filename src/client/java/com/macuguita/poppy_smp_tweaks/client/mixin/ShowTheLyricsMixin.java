package com.macuguita.poppy_smp_tweaks.client.mixin;

import com.macuguita.poppy_smp_tweaks.client.echo.ShowTheLyricsCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Holds back the Show the Lyrics mod's in-world text while echolocation would black it out. */
@Pseudo
@Mixin(targets = "com.showthelyrics.render.Lyrics3DRenderer", remap = false)
public class ShowTheLyricsMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
	private static void poppy$deferLyrics(CallbackInfo ci) {
		if (ShowTheLyricsCompat.shouldDefer()) ci.cancel();
	}
}
