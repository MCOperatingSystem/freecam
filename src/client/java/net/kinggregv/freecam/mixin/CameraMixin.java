package net.kinggregv.freecam.mixin;

import net.kinggregv.freecam.Freecam;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Puts the camera where freecam is, right after Minecraft put it at the player. */
@Mixin(Camera.class)
abstract class CameraMixin {
	@Shadow private Vec3 position;
	@Shadow private float xRot;
	@Shadow private float yRot;
	@Shadow private boolean detached;

	@Shadow protected abstract void setPosition(Vec3 position);

	@Shadow protected abstract void setRotation(float yRot, float xRot);

	//? if >=26.1 {
	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void freecam_mcos$fly(float partialTicks, CallbackInfo ci) {
	//?} else {
	/*@Inject(method = "setup", at = @At("TAIL"))
	private void freecam_mcos$fly(net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity entity,
			boolean thirdPerson, boolean mirrored, float partialTicks, CallbackInfo ci) {
	*///?}
		if (!Freecam.active()) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		Freecam.frame(mc, position, yRot, xRot);
		setRotation(Freecam.yaw(), Freecam.pitch());
		setPosition(Freecam.position());
		detached = Freecam.showPlayer(partialTicks); // draws your player
	}
}
