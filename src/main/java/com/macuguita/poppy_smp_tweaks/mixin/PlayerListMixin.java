package com.macuguita.poppy_smp_tweaks.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public class PlayerListMixin {

	// Vanilla unloads a leaving player's mount along with them, which would remove the carrying player from the world.
	@Inject(method = "remove", at = @At("HEAD"))
	private void poppy_smp_tweaks$dismountFromPlayer(ServerPlayer player, CallbackInfo ci) {
		if (player.getVehicle() instanceof Player) {
			player.stopRiding();
		}
	}
}
