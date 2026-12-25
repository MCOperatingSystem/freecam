package net.kinggregv.freecam.mixin;

import net.kinggregv.freecam.Freecam;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No floating hand in front of the camera, and no block outline when clicking does nothing. */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void freecam_mcos$noHand(CallbackInfo ci) {
		if (Freecam.active()) ci.cancel();
	}

	@Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
	private void freecam_mcos$noOutline(CallbackInfoReturnable<Boolean> cir) {
		if (Freecam.blocksClicks()) cir.setReturnValue(false);
	}
}
