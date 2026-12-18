package com.purpletasticman.purpletimer.util;

import java.util.Locale;

/**
 * Small helpers for turning milliseconds into the text shown on screen.
 *
 * @author PurpletasticMan
 */
public final class TimeFormat {
	/** 99 hours, 59 minutes, 59 seconds. */
	public static final long MAX_SECONDS = 99L * 3600 + 59 * 60 + 59;

	private TimeFormat() {
	}

	/** Formats as mm:ss, or h:mm:ss once there is at least an hour left. Rounds up so 0.4s still shows 00:01. */
	public static String format(long millis) {
		long total = Math.max(0, (millis + 999) / 1000);
		long hours = total / 3600;
		long minutes = (total % 3600) / 60;
		long seconds = total % 60;
		if (hours > 0) {
			return String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds);
		}
		return String.format(Locale.ROOT, "%02d:%02d", minutes, seconds);
	}
}
