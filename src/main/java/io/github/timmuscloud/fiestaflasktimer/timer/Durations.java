package io.github.timmuscloud.fiestaflasktimer.timer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the time formats Hypixel uses: "1h 5m 3s", "59m", "45s" and "59:12" or "1:02:03". */
public final class Durations {
	private static final Pattern UNIT = Pattern.compile("(\\d+)\\s*([dhms])");
	private static final Pattern CLOCK = Pattern.compile("(?:(\\d+):)?(\\d+):(\\d{2})");

	private Durations() {
	}

	/** Milliseconds for a "1h 5m 3s" style time, or -1 if there is none. */
	public static long parseUnits(String text) {
		Matcher m = UNIT.matcher(text);
		long total = 0;
		boolean any = false;
		while (m.find()) {
			any = true;
			long n = Long.parseLong(m.group(1));
			total += switch (m.group(2)) {
				case "d" -> n * 86_400_000L;
				case "h" -> n * 3_600_000L;
				case "m" -> n * 60_000L;
				default -> n * 1_000L;
			};
		}
		return any ? total : -1;
	}

	/** The size of the smallest unit shown, so "59m" is 60 seconds and "45s" is 1 second. */
	public static long granularity(String text) {
		Matcher m = UNIT.matcher(text);
		long smallest = 86_400_000L;
		while (m.find()) {
			long unit = switch (m.group(2)) {
				case "d" -> 86_400_000L;
				case "h" -> 3_600_000L;
				case "m" -> 60_000L;
				default -> 1_000L;
			};
			smallest = Math.min(smallest, unit);
		}
		return smallest;
	}

	/** Milliseconds for a "59:12" or "1:02:03" style time, or -1 if there is none. */
	public static long parseClock(String text) {
		Matcher m = CLOCK.matcher(text);
		if (!m.find()) {
			return -1;
		}
		long hours = m.group(1) == null ? 0 : Long.parseLong(m.group(1));
		return (hours * 3600 + Long.parseLong(m.group(2)) * 60 + Long.parseLong(m.group(3))) * 1000L;
	}

	/** "42:17" or "1:02:03" for showing on screen. */
	public static String format(long ms) {
		long total = Math.max(0, (ms + 999) / 1000);
		long h = total / 3600;
		long m = (total % 3600) / 60;
		long s = total % 60;
		return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
	}
}
