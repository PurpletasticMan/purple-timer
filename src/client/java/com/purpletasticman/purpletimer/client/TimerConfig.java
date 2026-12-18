package com.purpletasticman.purpletimer.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.purpletasticman.purpletimer.PurpleTimer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * The settings screen values, saved to config/purpletimer.json.
 *
 * @author PurpletasticMan
 */
public final class TimerConfig {
	public enum Corner {
		TOP_RIGHT("purpletimer.corner.top_right"),
		TOP_LEFT("purpletimer.corner.top_left"),
		BOTTOM_RIGHT("purpletimer.corner.bottom_right"),
		BOTTOM_LEFT("purpletimer.corner.bottom_left");

		public final String translationKey;

		Corner(String translationKey) {
			this.translationKey = translationKey;
		}

		public Corner next() {
			Corner[] all = values();
			return all[(ordinal() + 1) % all.length];
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String DEFAULT_COLOR = "#B66BFF";
	private static TimerConfig instance = new TimerConfig();

	public String nickname = "";
	public String color = DEFAULT_COLOR;
	public boolean showHud = true;
	public boolean playSound = true;
	public Corner hudCorner = Corner.TOP_RIGHT;

	public static TimerConfig get() {
		return instance;
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("purpletimer.json");
	}

	public static void load() {
		Path path = file();
		if (!Files.exists(path)) {
			save();
			return;
		}
		try {
			TimerConfig loaded = GSON.fromJson(Files.readString(path), TimerConfig.class);
			if (loaded != null) {
				if (loaded.hudCorner == null) {
					loaded.hudCorner = Corner.TOP_RIGHT;
				}
				if (loaded.nickname == null) {
					loaded.nickname = "";
				}
				if (loaded.color == null || parseColor(loaded.color) == null) {
					loaded.color = DEFAULT_COLOR;
				}
				instance = loaded;
			}
		} catch (IOException | RuntimeException e) {
			PurpleTimer.LOGGER.warn("Could not read purpletimer.json, using defaults", e);
		}
	}

	public static void save() {
		try {
			Files.writeString(file(), GSON.toJson(instance));
		} catch (IOException e) {
			PurpleTimer.LOGGER.warn("Could not save purpletimer.json", e);
		}
	}

	/** The accent colour as opaque ARGB. */
	public int accent() {
		Integer parsed = parseColor(color);
		return parsed != null ? parsed : parseColor(DEFAULT_COLOR);
	}

	/** The nickname if one is set, otherwise the fallback (the player's username). */
	public String displayName(String fallback) {
		String trimmed = nickname == null ? "" : nickname.trim();
		return trimmed.isEmpty() ? fallback : trimmed;
	}

	/** Accepts #RRGGBB, RRGGBB or 0xRRGGBB. Returns opaque ARGB, or null if it is not a colour code. */
	public static Integer parseColor(String text) {
		if (text == null) {
			return null;
		}
		String s = text.trim();
		if (s.startsWith("#")) {
			s = s.substring(1);
		} else if (s.startsWith("0x") || s.startsWith("0X")) {
			s = s.substring(2);
		}
		if (s.length() != 6) {
			return null;
		}
		try {
			return 0xFF000000 | Integer.parseInt(s, 16);
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
