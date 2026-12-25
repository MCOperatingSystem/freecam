package net.kinggregv.freecam.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.kinggregv.freecam.Freecam;
import net.kinggregv.freecam.FreecamClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The mouse turns the camera instead of the player, and the wheel changes the flying speed. */
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
	@Shadow @Final private Minecraft minecraft;

	@WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private void freecam_mcos$turnCamera(LocalPlayer player, double dx, double dy, Operation<Void> original) {
		if (Freecam.active()) Freecam.turn(dx, dy);
		else original.call(player, dx, dy);
	}

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void freecam_mcos$changeSpeed(long window, double dx, double dy, CallbackInfo ci) {
		if (!Freecam.active() || FreecamClient.screen(minecraft) != null) return;
		Freecam.scroll(minecraft, dy);
		ci.cancel();
	}
}
