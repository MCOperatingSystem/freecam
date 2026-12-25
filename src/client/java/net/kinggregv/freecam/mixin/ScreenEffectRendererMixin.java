package net.kinggregv.freecam.mixin;

import net.kinggregv.freecam.Freecam;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * No "stuck in a block", water or fire picture over the screen while flying: the camera may go
 * through blocks (26.4 looks at the camera's block), and water and fire are about the player.
 */
@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	//? if >=26.2 {
	@Inject(method = {"submitBlockSprite", "submitWater", "submitFire"}, at = @At("HEAD"), cancellable = true, require = 3)
	//?} else {
	/*@Inject(method = {"renderTex", "renderWater", "renderFire"}, at = @At("HEAD"), cancellable = true, require = 3)
	*///?}
	private static void freecam_mcos$noOverlay(CallbackInfo ci) {
		if (Freecam.active()) ci.cancel();
	}
}
