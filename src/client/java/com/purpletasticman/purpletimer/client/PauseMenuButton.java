package com.purpletasticman.purpletimer.client;

import com.purpletasticman.purpletimer.PurpleTimer;
import com.purpletasticman.purpletimer.client.screen.TimerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Builds the timer icon button for the pause menu and works out where it goes.
 * It looks for the small 20x20 icon buttons in the middle of the screen and sits right after the last one,
 * so icons added by other mods don't overlap with it.
 *
 * @author PurpletasticMan
 */
public final class PauseMenuButton {
	private static final Identifier ICON = PurpleTimer.id("icon/timer");

	private PauseMenuButton() {
	}

	public static AbstractWidget create(Screen screen) {
		AbstractWidget anchor = null;
		for (GuiEventListener child : screen.children()) {
			if (child instanceof AbstractWidget widget
					&& widget.getWidth() == 20
					&& widget.getHeight() == 20
					&& widget.getX() > screen.width / 4
					&& widget.getX() < screen.width * 3 / 4) {
				if (anchor == null || widget.getX() > anchor.getX()) {
					anchor = widget;
				}
			}
		}

		int x;
		int y;
		if (anchor != null) {
			x = anchor.getX() + anchor.getWidth() + 4;
			y = anchor.getY();
		} else {
			// could not find the icon row (another mod changed the menu), so park it in the top left corner
			x = 6;
			y = 6;
		}

		SpriteIconButton button = SpriteIconButton.builder(
				Component.translatable("purpletimer.button"),
				b -> Minecraft.getInstance().gui.setScreen(new TimerScreen(screen)),
				true)
				.width(20)
				.sprite(ICON, 15, 15)
				.build();
		button.setPosition(x, y);
		button.setTooltip(Tooltip.create(Component.translatable("purpletimer.button.tooltip")));
		return button;
	}
}
