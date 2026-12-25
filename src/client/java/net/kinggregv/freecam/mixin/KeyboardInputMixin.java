package net.kinggregv.freecam.mixin;

import net.kinggregv.freecam.Freecam;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The movement keys fly the camera, so the player stands still. */
@Mixin(KeyboardInput.class)
abstract class KeyboardInputMixin extends ClientInput {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void freecam_mcos$standStill(CallbackInfo ci) {
		if (!Freecam.active()) return;
		keyPresses = new Input(false, false, false, false, false, Freecam.sneaking(), false);
		moveVector = Vec2.ZERO;
		ci.cancel();
	}
}
