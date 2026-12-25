package net.kinggregv.freecam;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** The settings, saved in config/freecam.properties. */
public final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("freecam.properties");
	public static final double MIN_SPEED = 1;
	public static final double MAX_SPEED = 100;

	/** Blocks per second. */
	public static double speed = 12;
	public static boolean throughBlocks = true;
	public static boolean stopOnDamage = true;
	/** Attack and use still work while flying, aimed where your player is looking. */
	public static boolean clicks = false;

	private Config() {}

	public static void setSpeed(double value) {
		speed = Double.isFinite(value) ? Math.max(MIN_SPEED, Math.min(MAX_SPEED, value)) : 12;
	}

	public static void load() {
		if (!Files.exists(FILE)) return;
		Properties p = new Properties();
		try (var in = Files.newInputStream(FILE)) {
			p.load(in);
			throughBlocks = bool(p, "fly-through-blocks", throughBlocks);
			stopOnDamage = bool(p, "stop-when-hurt", stopOnDamage);
			clicks = bool(p, "clicks", clicks);
			setSpeed(Double.parseDouble(p.getProperty("speed", "12").strip()));
		} catch (Exception e) {
			FreecamClient.LOG.warn("Couldn't read all of {}, using defaults for the rest", FILE, e);
		}
	}

	private static boolean bool(Properties p, String key, boolean fallback) {
		String s = p.getProperty(key, "").strip();
		return s.equalsIgnoreCase("true") || !s.equalsIgnoreCase("false") && fallback;
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("speed", Double.toString(Math.round(speed * 10) / 10.0));
		p.setProperty("fly-through-blocks", Boolean.toString(throughBlocks));
		p.setProperty("stop-when-hurt", Boolean.toString(stopOnDamage));
		p.setProperty("clicks", Boolean.toString(clicks));
		try (var out = Files.newOutputStream(FILE)) {
			p.store(out, "Freecam");
		} catch (IOException e) {
			FreecamClient.LOG.warn("Couldn't save {}", FILE, e);
		}
	}
}
