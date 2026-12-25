package net.kinggregv.freecam;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Freecam: fly the camera around while your player stays where it is. */
public final class FreecamClient implements ClientModInitializer {
	public static final String ID = "freecam_mcos";
	public static final Logger LOG = LoggerFactory.getLogger("Freecam");
	private static KeyMapping key;

	@Override
	public void onInitializeClient() {
		Config.load();
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
		KeyMapping mapping = new KeyMapping("key.freecam_mcos.toggle", InputConstants.KEY_F4, category);
		//? if >=26.1 {
		key = KeyMappingHelper.registerKeyMapping(mapping);
		//?} else {
		/*key = KeyBindingHelper.registerKeyBinding(mapping);
		*///?}

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (key.consumeClick()) Freecam.toggle(mc);
			Freecam.tick(mc);
		});
	}

	/** The key that turns freecam on and off, as shown in Controls. */
	public static Component keyName() {
		return key.getTranslatedKeyMessage();
	}

	public static void setScreen(Minecraft mc, Screen screen) {
		//? if >=26.2 {
		mc.gui.setScreen(screen);
		//?} else {
		/*mc.setScreen(screen);
		*///?}
	}

	public static Screen screen(Minecraft mc) {
		//? if >=26.2 {
		return mc.gui.screen();
		//?} else {
		/*return mc.screen;
		*///?}
	}
}
