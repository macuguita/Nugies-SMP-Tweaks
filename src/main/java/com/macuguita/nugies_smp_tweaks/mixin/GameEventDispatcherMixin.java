package com.macuguita.nugies_smp_tweaks.mixin;

import com.macuguita.nugies_smp_tweaks.mechanic.EcholocationHandler;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameEventDispatcher.class)
public class GameEventDispatcherMixin {
	@Shadow
	@Final
	private ServerLevel level;

	@Inject(method = "post", at = @At("HEAD"))
	private void nugies$echoHearing(Holder<GameEvent> event, Vec3 pos, GameEvent.Context context, CallbackInfo ci) {
		EcholocationHandler.onGameEvent(level, event, pos, context);
	}
}
