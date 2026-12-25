package net.kinggregv.freecam.mixin;

import net.kinggregv.freecam.Freecam;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Clicking does nothing while flying (unless turned on), so you don't hit things you can't see. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void freecam_mcos$noAttack(CallbackInfoReturnable<Boolean> cir) {
		if (Freecam.blocksClicks()) cir.setReturnValue(false);
	}

	@ModifyVariable(method = "continueAttack", at = @At("HEAD"), argsOnly = true)
	private boolean freecam_mcos$noMining(boolean down) {
		return down && !Freecam.blocksClicks();
	}

	@Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void freecam_mcos$noUse(CallbackInfo ci) {
		if (Freecam.blocksClicks()) ci.cancel();
	}

	//? if >=26.1 {
	@Inject(method = "pickBlockOrEntity", at = @At("HEAD"), cancellable = true)
	//?} else {
	/*@Inject(method = "pickBlock", at = @At("HEAD"), cancellable = true)
	*///?}
	private void freecam_mcos$noPick(CallbackInfo ci) {
		if (Freecam.blocksClicks()) ci.cancel();
	}
}
