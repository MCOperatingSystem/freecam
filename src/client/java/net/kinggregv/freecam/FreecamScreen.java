package net.kinggregv.freecam;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Freecam's settings, from Mod Menu. */
public final class FreecamScreen extends Screen {
	private static final int W = 310;
	private final Screen parent;

	public FreecamScreen(Screen parent) {
		super(Component.translatable("freecam_mcos.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int y = Math.max(6, height / 2 - 85);
		text(getTitle(), y);
		text(Component.translatable("freecam_mcos.help", FreecamClient.keyName()), y + 14);
		y += 32;
		SpeedSlider slider = new SpeedSlider((width - W) / 2, y);
		slider.setTooltip(Tooltip.create(Component.translatable("freecam_mcos.speed.tip")));
		addRenderableWidget(slider);
		toggle("through", y + 24, Config.throughBlocks, v -> Config.throughBlocks = v);
		toggle("hurt_stop", y + 48, Config.stopOnDamage, v -> Config.stopOnDamage = v);
		toggle("clicks", y + 72, Config.clicks, v -> Config.clicks = v);
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
			.bounds((width - W) / 2, y + 104, W, 20).build());
	}

	private void text(Component line, int y) {
		int w = font.width(line);
		addRenderableWidget(new StringWidget((width - w) / 2, y, w, 12, line, font));
	}

	private void toggle(String name, int y, boolean on, Consumer<Boolean> set) {
		addRenderableWidget(CycleButton.onOffBuilder(on)
			.withTooltip(v -> Tooltip.create(Component.translatable("freecam_mcos.option." + name + ".tip")))
			.create((width - W) / 2, y, W, 20, Component.translatable("freecam_mcos.option." + name), (b, v) -> set.accept(v)));
	}

	@Override
	public void removed() {
		Config.save();
	}

	@Override
	public void onClose() {
		FreecamClient.setScreen(minecraft, parent);
	}

	/** Logarithmic, so slow speeds are as easy to pick as fast ones. */
	private static final class SpeedSlider extends AbstractSliderButton {
		private static final double RANGE = Math.log(Config.MAX_SPEED / Config.MIN_SPEED);

		SpeedSlider(int x, int y) {
			super(x, y, W, 20, Component.empty(), Math.log(Config.speed / Config.MIN_SPEED) / RANGE);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.translatable("freecam_mcos.speed", Freecam.speedText()));
		}

		@Override
		protected void applyValue() {
			Config.setSpeed(Config.MIN_SPEED * Math.exp(value * RANGE));
		}
	}
}
