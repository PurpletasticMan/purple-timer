package com.purpletasticman.purpletimer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * The purple look shared by the screens and the HUD.
 *
 * @author PurpletasticMan
 */
public final class Theme {
	public static final int BACKGROUND = 0xF0160B28;
	public static final int TEXT = 0xFFF1E6FF;
	public static final int MUTED = 0xFFA58BCB;
	public static final int GREEN = 0xFF5BE585;
	public static final int RED = 0xFFFF6B8A;

	private Theme() {
	}

	public static int accent() {
		return TimerConfig.get().accent();
	}

	/** A dark purple box with an accent coloured border. */
	public static void box(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
		graphics.fill(x, y, x + width, y + height, BACKGROUND);
		graphics.outline(x, y, width, height, accent());
	}
}
