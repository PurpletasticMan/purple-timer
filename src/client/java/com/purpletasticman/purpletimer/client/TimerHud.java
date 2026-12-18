package com.purpletasticman.purpletimer.client;

import com.purpletasticman.purpletimer.PurpleTimer;
import com.purpletasticman.purpletimer.util.TimeFormat;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * The little box with your head, name and time left.
 *
 * @author PurpletasticMan
 */
public final class TimerHud {
	private static final int HEAD = 20;
	private static final int PAD = 5;
	private static final int HEIGHT = 32;
	private static final int MARGIN = 6;

	private TimerHud() {
	}

	public static void register() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, PurpleTimer.id("timer"), TimerHud::extract);
	}

	private static void extract(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		TimerConfig config = TimerConfig.get();
		if (!config.showHud) {
			return;
		}
		ClientTimer.View view = ClientTimer.view();
		if (view.phase() == ClientTimer.Phase.IDLE) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return;
		}

		Font font = mc.font;
		long now = System.currentTimeMillis();
		boolean finished = view.phase() == ClientTimer.Phase.FINISHED;
		boolean flashOn = (now / 400) % 2 == 0;

		String name = config.displayName(mc.player.getName().getString());
		String time = finished ? "TIME'S UP!" : TimeFormat.format(view.remainingMs());
		int accent = config.accent();
		int timeColor = accent;
		if (finished) {
			timeColor = flashOn ? Theme.RED : Theme.TEXT;
		} else if (view.remainingMs() <= 10_000) {
			timeColor = Theme.RED;
		}

		int textWidth = Math.max(font.width(name), font.width(time));
		int width = Math.max(96, PAD + HEAD + PAD + textWidth + PAD);
		int guiWidth = graphics.guiWidth();
		int guiHeight = graphics.guiHeight();

		int x;
		int y;
		switch (config.hudCorner) {
			case TOP_LEFT -> {
				x = MARGIN;
				y = MARGIN;
			}
			case BOTTOM_RIGHT -> {
				x = guiWidth - width - MARGIN;
				y = guiHeight - HEIGHT - 40;
			}
			case BOTTOM_LEFT -> {
				x = MARGIN;
				y = guiHeight - HEIGHT - 60;
			}
			default -> {
				x = guiWidth - width - MARGIN;
				y = MARGIN;
			}
		}

		Theme.box(graphics, x, y, width, HEIGHT);
		HeadRenderer.draw(graphics, mc.player.getUUID(), x + PAD, y + 6, HEAD);
		int textX = x + PAD + HEAD + PAD;
		graphics.text(font, name, textX, y + 7, Theme.TEXT, false);
		graphics.text(font, time, textX, y + 18, timeColor, false);

		// thin progress bar along the bottom edge
		if (!finished && view.durationMs() > 0) {
			float left = Math.min(1.0F, view.remainingMs() / (float) view.durationMs());
			int barWidth = Math.round((width - 2) * left);
			graphics.fill(x + 1, y + HEIGHT - 3, x + 1 + barWidth, y + HEIGHT - 1, accent);
		}
	}
}
