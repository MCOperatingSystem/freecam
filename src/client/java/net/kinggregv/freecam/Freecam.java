package net.kinggregv.freecam;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The flying camera. Only what you see moves: the player stands still where it was, and nothing
 * about the camera is sent to the server. The mixins ask this class where the camera is and
 * keep the movement keys and the mouse away from the player.
 */
public final class Freecam {
	private static final double SPRINT = 2.5;
	/** How fast the camera reaches the speed you ask for, per second. */
	private static final double RESPONSE = 12;
	/** Closer to the player's eyes than this, the player isn't drawn (you'd see the inside of its head). */
	private static final double INSIDE_HEAD = 0.8;
	/** Half the camera's size when it can't fly through blocks; more than the 0.05 near plane needs. */
	private static final double RADIUS = 0.15;

	private static boolean active;
	/** Turned on, but the first frame hasn't told us where the camera starts yet. */
	private static boolean starting;
	private static Vec3 pos = Vec3.ZERO;
	private static Vec3 velocity = Vec3.ZERO;
	private static float yaw;
	private static float pitch;
	private static long lastFrame;

	private static LocalPlayer player;
	private static ClientLevel level;
	private static boolean sneaking;
	private static int lastHurtTime;
	private static float lastHealth;
	private static boolean smartCullBefore;

	private Freecam() {}

	public static boolean active() {
		return active;
	}

	public static boolean blocksClicks() {
		return active && !Config.clicks;
	}

	/** Whether the player was sneaking when freecam went on: it keeps sneaking, so it can't slip off an edge. */
	public static boolean sneaking() {
		return sneaking;
	}

	public static Vec3 position() {
		return pos;
	}

	public static void toggle(Minecraft mc) {
		if (active) {
			stop(mc);
			message(mc, Component.translatable("freecam_mcos.off"));
		} else if (mc.player != null && mc.level != null && mc.player.isAlive()) {
			start(mc);
			message(mc, Component.translatable("freecam_mcos.on"));
		}
	}

	private static void start(Minecraft mc) {
		player = mc.player;
		level = mc.level;
		sneaking = player.input.keyPresses.shift();
		lastHurtTime = player.hurtTime;
		lastHealth = player.getHealth();
		smartCullBefore = mc.smartCull;
		velocity = Vec3.ZERO;
		starting = true;
		active = true;
	}

	public static void stop(Minecraft mc) {
		if (!active) return;
		active = false;
		starting = false;
		mc.smartCull = smartCullBefore;
		player = null;
		level = null;
		Config.save(); // the scroll wheel may have changed the speed
	}

	/** Goes back to the player when it dies, changes dimension, leaves the world or gets hurt. */
	static void tick(Minecraft mc) {
		if (!active) return;
		if (mc.player != player || mc.level != level || !player.isAlive()) {
			stop(mc);
			return;
		}
		boolean hurt = player.hurtTime > lastHurtTime || player.getHealth() < lastHealth;
		lastHurtTime = player.hurtTime;
		lastHealth = player.getHealth();
		if (hurt && Config.stopOnDamage) {
			stop(mc);
			message(mc, Component.translatable("freecam_mcos.hurt"));
		}
	}

	/** Called once per frame, with where Minecraft would have put the camera. */
	public static void frame(Minecraft mc, Vec3 vanillaPos, float vanillaYaw, float vanillaPitch) {
		long now = System.nanoTime();
		if (starting) {
			starting = false;
			pos = vanillaPos;
			yaw = vanillaYaw;
			pitch = vanillaPitch;
			lastFrame = now;
		}
		// After a lag spike, don't jump further than a tenth of a second of flying
		double dt = Math.min((now - lastFrame) / 1e9, 0.1);
		lastFrame = now;
		if (!mc.isPaused()) move(mc, dt);

		// Inside a solid block Minecraft would think nothing is visible
		mc.smartCull = smartCullBefore && !insideBlock(mc);
	}

	private static void move(Minecraft mc, double dt) {
		double forward = 0, left = 0, up = 0;
		var o = mc.options;
		if (FreecamClient.screen(mc) == null) {
			forward = axis(o.keyUp.isDown(), o.keyDown.isDown());
			left = axis(o.keyLeft.isDown(), o.keyRight.isDown());
			up = axis(o.keyJump.isDown(), o.keyShift.isDown());
		}
		double rad = Math.toRadians(yaw);
		Vec3 wanted = new Vec3(
			-Math.sin(rad) * forward + Math.cos(rad) * left,
			up,
			Math.cos(rad) * forward + Math.sin(rad) * left);
		if (wanted.lengthSqr() > 0) {
			wanted = wanted.normalize().scale(Config.speed * (o.keySprint.isDown() ? SPRINT : 1));
		}
		velocity = velocity.add(wanted.subtract(velocity).scale(1 - Math.exp(-RESPONSE * dt)));
		if (wanted.lengthSqr() == 0 && velocity.lengthSqr() < 1e-4) {
			velocity = Vec3.ZERO;
			return;
		}

		Vec3 step = velocity.scale(dt);
		if (!Config.throughBlocks) {
			AABB box = new AABB(pos, pos).inflate(RADIUS);
			step = Entity.collideBoundingBox((Entity) null, step, box, mc.level, List.of());
		}
		pos = clamp(mc, pos.add(step));
	}

	/** Keeps the camera where there are chunks to see, so you can't get lost in the void. */
	private static Vec3 clamp(Minecraft mc, Vec3 p) {
		double reach = mc.options.getEffectiveRenderDistance() * 16;
		return new Vec3(
			Math.clamp(p.x, player.getX() - reach, player.getX() + reach),
			Math.clamp(p.y, mc.level.getMinY() - 64.0, mc.level.getMaxY() + 256.0),
			Math.clamp(p.z, player.getZ() - reach, player.getZ() + reach));
	}

	private static double axis(boolean plus, boolean minus) {
		return plus == minus ? 0 : plus ? 1 : -1;
	}

	private static boolean insideBlock(Minecraft mc) {
		return mc.level.getBlockState(net.minecraft.core.BlockPos.containing(pos)).isSolidRender();
	}

	/** Mouse movement, in the units of Entity.turn. */
	public static void turn(double dx, double dy) {
		yaw += (float) dx * 0.15F;
		pitch = Math.clamp(pitch + (float) dy * 0.15F, -90F, 90F);
	}

	public static void scroll(Minecraft mc, double amount) {
		if (amount == 0) return;
		Config.setSpeed(Config.speed * Math.pow(1.15, Math.clamp(amount, -3.0, 3.0)));
		message(mc, Component.translatable("freecam_mcos.speed", speedText()));
	}

	static String speedText() {
		return Config.speed < 10 ? String.format("%.1f", Config.speed) : Long.toString(Math.round(Config.speed));
	}

	public static float yaw() {
		return yaw;
	}

	public static float pitch() {
		return pitch;
	}

	public static boolean showPlayer(float partialTicks) {
		return pos.distanceToSqr(player.getEyePosition(partialTicks)) > INSIDE_HEAD * INSIDE_HEAD;
	}

	private static void message(Minecraft mc, Component text) {
		if (mc.player == null) return;
		//? if >=26.1 {
		mc.player.sendOverlayMessage(text);
		//?} else {
		/*mc.player.displayClientMessage(text, true);
		*///?}
	}
}
