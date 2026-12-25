package net.kinggregv.freecam.test;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.kinggregv.freecam.Config;
import net.kinggregv.freecam.Freecam;
import net.kinggregv.freecam.FreecamScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Plays a real (superflat, floor at y -60) world with real key presses. Prints "[freecam smoke test] OK". */
public final class FreecamTest implements FabricClientGameTest {
	private static final BlockPos TARGET = new BlockPos(0, -59, 2);
	private ClientGameTestContext ctx;
	private TestInput in;

	@Override
	public void runTest(ClientGameTestContext ctx) {
		this.ctx = ctx;
		in = ctx.getInput();
		ctx.setScreen(() -> new FreecamScreen(null));
		ctx.waitTicks(5);
		ctx.takeScreenshot("settings");
		ctx.setScreen(() -> null);

		try (TestSingleplayerContext world = ctx.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			server.runCommand("gamemode survival @a");
			server.runCommand("fill -6 -60 6 6 -54 9 minecraft:stone");
			server.runCommand("setblock 0 -59 2 minecraft:dirt");
			server.runCommand("tp @a 0.5 -60 0.5 0 0");
			ctx.waitTicks(60);

			flying();
			clicking();
			walls();
			sneaking();
			f4();
			server.runCommand("damage @p 1");
			ctx.waitTicks(10);
			check(!Freecam.active(), "getting hurt didn't turn it off");
			check(ctx.computeOnClient(mc -> mc.smartCull), "smartCull not restored");
			ctx.waitTicks(20);
			f4();
			server.runCommand("execute in minecraft:the_nether run tp @p 0 100 0");
			ctx.waitTicks(60);
			check(!Freecam.active(), "changing dimension didn't turn it off");
		}
		System.out.println("[freecam smoke test] OK");
		System.out.flush();
	}

	private void flying() {
		Vec3 body = body();
		float yaw = bodyYaw();
		f4();
		check(Freecam.active(), "F4 didn't turn it on");
		check(Freecam.position().distanceTo(body.add(0, 1.62, 0)) < 0.01, "doesn't start at the eyes: " + Freecam.position());
		ctx.takeScreenshot("start");

		in.holdKeyFor(o -> o.keyUp, 5);
		check(Freecam.position().z > body.z + 0.3, "W doesn't fly forward: " + Freecam.position());
		// on into the middle of the wall, then out the other side
		flyUntil(o -> o.keyUp, p -> p.z > 7.5);
		check(!ctx.computeOnClient(mc -> mc.smartCull), "still culling inside a block");
		check(skyVisible(ctx.takeScreenshot("inside-wall")), "can't see out from inside a block");
		flyUntil(o -> o.keyUp, p -> p.z > 14);
		double y = Freecam.position().y;
		flyUntil(o -> o.keyJump, p -> p.y > y + 14);
		flyUntil(o -> o.keyLeft, p -> p.x > 5);

		in.moveCursor(1, 1); // Minecraft ignores the first one after grabbing the mouse
		in.moveCursor(1000, 150);
		ctx.waitTicks(3);
		check(Math.abs(Freecam.yaw() - yaw) > 20, "the mouse doesn't turn the camera; window active: "
			+ ctx.computeOnClient(mc -> mc.isWindowActive()) + ", mouse grabbed: " + ctx.computeOnClient(mc -> mc.mouseHandler.isMouseGrabbed()));
		check(Freecam.pitch() > 3, "the mouse doesn't tilt the camera");
		lookAt(body.add(0, 1, 0));
		ctx.waitTicks(10);
		ctx.takeScreenshot("over-wall");
		flyUntil(o -> o.keyUp, p -> p.z < 5);
		flyUntil(o -> o.keyShift, p -> p.y < -56);
		lookAt(body.add(0, 1, 0));
		ctx.waitTicks(10);
		ctx.takeScreenshot("your-player");

		double speed = Config.speed;
		int slot = ctx.computeOnClient(mc -> mc.player.getInventory().getSelectedSlot());
		in.scroll(1);
		ctx.waitTicks(2);
		check(Config.speed > speed, "scrolling doesn't change the speed");
		check(slot == ctx.computeOnClient(mc -> mc.player.getInventory().getSelectedSlot()), "scrolling changed the hotbar slot");
		in.scroll(-1);
		ctx.waitTicks(2);
		ctx.takeScreenshot("speed");

		check(body().distanceTo(body) < 0.001, "the player moved to " + body());
		check(bodyYaw() == yaw, "the player turned");
		f4();
		check(!Freecam.active(), "F4 didn't turn it off");
		ctx.waitTicks(2);
		Vec3 camera = ctx.computeOnClient(mc -> mc.player.getEyePosition());
		check(camera.distanceTo(body.add(0, 1.62, 0)) < 0.01, "not back at the player");
		ctx.takeScreenshot("back");
	}

	private void clicking() {
		ctx.waitTicks(5);
		check(ctx.computeOnClient(mc -> mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult b && b.getBlockPos().equals(TARGET)),
			"test setup: not looking at the dirt");
		f4();
		in.holdMouseFor(InputConstants.MOUSE_BUTTON_LEFT, 40);
		check(targetThere(), "clicking mined a block");
		Config.clicks = true;
		in.holdMouseFor(InputConstants.MOUSE_BUTTON_LEFT, 40);
		check(!targetThere(), "clicking doesn't mine when turned on");
		Config.clicks = false;
		f4();
	}

	private void walls() {
		Config.throughBlocks = false;
		f4();
		in.holdKeyFor(o -> o.keyShift, 30);
		check(Freecam.position().y > -60 && Freecam.position().y < -59, "fell through the floor: " + Freecam.position());
		in.holdKeyFor(o -> o.keyUp, 60);
		check(Freecam.position().z > 5 && Freecam.position().z < 6, "went into the wall: " + Freecam.position());
		Config.throughBlocks = true;
		f4();
	}

	private void sneaking() {
		in.holdKey(o -> o.keyShift);
		ctx.waitTicks(3);
		f4();
		in.releaseKey(o -> o.keyShift);
		ctx.waitTicks(5);
		check(ctx.computeOnClient(mc -> mc.player.isShiftKeyDown()), "stopped sneaking");
		f4();
		ctx.waitTicks(3);
		check(!ctx.computeOnClient(mc -> mc.player.isShiftKeyDown()), "still sneaking afterwards");
	}

	private void f4() {
		in.pressKey(InputConstants.getKey("key.keyboard.f4"));
		ctx.waitTicks(2);
	}

	private void flyUntil(java.util.function.Function<net.minecraft.client.Options, net.minecraft.client.KeyMapping> key,
			java.util.function.Predicate<Vec3> there) {
		in.holdKey(key);
		ctx.waitFor(mc -> there.test(Freecam.position()), 400);
		in.releaseKey(key);
		ctx.waitTicks(10);
	}

	/** Whether the top of the picture is bright: the sky, seen from inside the wall. */
	private static boolean skyVisible(java.nio.file.Path screenshot) {
		try {
			var image = javax.imageio.ImageIO.read(screenshot.toFile());
			return (image.getRGB(image.getWidth() / 2, image.getHeight() / 8) & 0xFF) > 100;
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private void lookAt(Vec3 target) {
		Vec3 d = target.subtract(Freecam.position());
		double yaw = Math.toDegrees(Math.atan2(-d.x, d.z));
		double pitch = -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
		ctx.runOnClient(mc -> Freecam.turn((yaw - Freecam.yaw()) / 0.15, (pitch - Freecam.pitch()) / 0.15));
	}

	private boolean targetThere() {
		return !ctx.computeOnClient(mc -> mc.level.getBlockState(TARGET).isAir());
	}

	private Vec3 body() {
		return ctx.computeOnClient(mc -> mc.player.position());
	}

	private float bodyYaw() {
		return ctx.computeOnClient(mc -> mc.player.getYRot());
	}

	private static void check(boolean ok, String problem) {
		if (!ok) throw new AssertionError(problem);
	}
}
