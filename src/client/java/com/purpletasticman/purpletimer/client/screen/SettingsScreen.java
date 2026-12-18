package com.purpletasticman.purpletimer.client.screen;

import com.purpletasticman.purpletimer.client.Theme;
import com.purpletasticman.purpletimer.client.TimerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Colour code, nickname and a few HUD options. Changes apply straight away and save when you leave.
 *
 * @author PurpletasticMan
 */
public class SettingsScreen extends Screen {
	private static final int WIDTH = 300;
	private static final int HEIGHT = 176;

	private final Screen parent;
	private int left;
	private int top;
	private EditBox colorBox;

	public SettingsScreen(Screen parent) {
		super(Component.translatable("purpletimer.screen.settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		TimerConfig config = TimerConfig.get();
		left = (this.width - WIDTH) / 2;
		top = (this.height - HEIGHT) / 2;
		this.addRenderableWidget(new PanelWidget(left, top, WIDTH, HEIGHT));

		colorBox = new EditBox(this.font, left + 52, top + 28, 72, 20, Component.translatable("purpletimer.settings.color"));
		colorBox.setMaxLength(9);
		colorBox.setValue(config.color);
		colorBox.setResponder(text -> {
			if (TimerConfig.parseColor(text) != null) {
				config.color = text.trim();
			}
		});
		this.addRenderableWidget(colorBox);

		EditBox nicknameBox = new EditBox(this.font, left + 220, top + 28, 70, 20, Component.translatable("purpletimer.settings.nickname"));
		nicknameBox.setMaxLength(16);
		nicknameBox.setValue(config.nickname);
		nicknameBox.setResponder(text -> config.nickname = text);
		this.addRenderableWidget(nicknameBox);

		this.addRenderableWidget(Button.builder(hudLabel(config), button -> {
			config.showHud = !config.showHud;
			button.setMessage(hudLabel(config));
		}).bounds(left + 10, top + 60, WIDTH - 20, 20).build());

		this.addRenderableWidget(Button.builder(soundLabel(config), button -> {
			config.playSound = !config.playSound;
			button.setMessage(soundLabel(config));
		}).bounds(left + 10, top + 84, WIDTH - 20, 20).build());

		this.addRenderableWidget(Button.builder(cornerLabel(config), button -> {
			config.hudCorner = config.hudCorner.next();
			button.setMessage(cornerLabel(config));
		}).bounds(left + 10, top + 108, WIDTH - 20, 20).build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("purpletimer.settings.done").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
				button -> this.onClose()).bounds(left + 10, top + HEIGHT - 30, WIDTH - 20, 20).build());
	}

	private static Component hudLabel(TimerConfig config) {
		return Component.translatable("purpletimer.settings.hud",
				Component.translatable(config.showHud ? "purpletimer.on" : "purpletimer.off"));
	}

	private static Component soundLabel(TimerConfig config) {
		return Component.translatable("purpletimer.settings.sound",
				Component.translatable(config.playSound ? "purpletimer.on" : "purpletimer.off"));
	}

	private static Component cornerLabel(TimerConfig config) {
		return Component.translatable("purpletimer.settings.corner", Component.translatable(config.hudCorner.translationKey));
	}

	@Override
	public void onClose() {
		TimerConfig.save();
		this.minecraft.setScreen(parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int accent = Theme.accent();

		graphics.text(this.font, Component.translatable("purpletimer.settings.title").withStyle(ChatFormatting.BOLD),
				left + 12, top + 11, accent, false);
		graphics.text(this.font, Component.translatable("purpletimer.settings.color"), left + 10, top + 34, Theme.TEXT, false);
		graphics.text(this.font, Component.translatable("purpletimer.settings.nickname"), left + 158, top + 34, Theme.TEXT, false);

		// little swatch that previews the colour you typed
		Integer preview = TimerConfig.parseColor(colorBox.getValue());
		int swatchX = left + 128;
		int swatchY = top + 30;
		graphics.fill(swatchX, swatchY, swatchX + 16, swatchY + 16, preview != null ? preview : Theme.RED);
		graphics.outline(swatchX, swatchY, 16, 16, Theme.TEXT);
	}
}
