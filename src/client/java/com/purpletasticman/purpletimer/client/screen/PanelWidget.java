package com.purpletasticman.purpletimer.client.screen;

import com.purpletasticman.purpletimer.client.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * The purple background box. It is a widget so it is drawn after the dimmed background
 * but before the buttons, no matter how the screen is rendered.
 *
 * @author PurpletasticMan
 */
public final class PanelWidget extends AbstractWidget {
	public PanelWidget(int x, int y, int width, int height) {
		super(x, y, width, height, Component.empty());
		this.active = false;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		Theme.box(graphics, getX(), getY(), getWidth(), getHeight());
		graphics.fill(getX(), getY(), getX() + getWidth(), getY() + 3, Theme.accent());
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
	}
}
