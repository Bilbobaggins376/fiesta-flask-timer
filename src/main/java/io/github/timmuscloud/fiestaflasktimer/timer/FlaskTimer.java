package io.github.timmuscloud.fiestaflasktimer.timer;

import io.github.timmuscloud.fiestaflasktimer.FiestaFlaskTimerClient;
import io.github.timmuscloud.fiestaflasktimer.Hypixel;
import io.github.timmuscloud.fiestaflasktimer.Settings;
import io.github.timmuscloud.fiestaflasktimer.recorder.SignalRecorder;
import io.github.timmuscloud.fiestaflasktimer.recorder.TabListFooter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Fiesta Flask countdown (tasks 7, 8 and 10).
 *
 * How it knows the time left, most trusted first:
 * 1. The /effects menu, when you open it yourself ("Remaining: 59:12").
 * 2. The tab list footer, which Hypixel updates by itself ("Fiesta Flask I: 59m").
 * 3. Its own countdown, started when you drink a flask (60 minutes).
 *
 * Hypixel pauses the flask while no Mining Fiesta is running. When the tab list time stops
 * going down, this timer pauses too, and it starts again as soon as the tab list moves.
 */
public final class FlaskTimer {
	public static final long FULL_DURATION_MS = 60 * 60_000L;

	/** A tab list line such as " Fiesta Flask I: 59m" or "Fiesta Flask I 1h". */
	private static final Pattern TAB_LINE = Pattern.compile("Fiesta Flask(?: [IVX]+)?[: ]+(?<time>(?:\\d+\\s*[dhms]\\s*)+)", Pattern.CASE_INSENSITIVE);
	/** Chat text that sounds like the flask was just drunk. Refined once a real recording arrives. */
	private static final Pattern CHAT_START = Pattern.compile("fiesta flask.*(drank|drink|consumed|gained|activated|buff)|(drank|consumed|gained|buff).*fiesta flask", Pattern.CASE_INSENSITIVE);
	/** Chat text that sounds like the flask ran out. */
	private static final Pattern CHAT_END = Pattern.compile("fiesta flask.*(expired|worn off|wore off|ran out|has ended|run out)", Pattern.CASE_INSENSITIVE);

	/** Extra wait before deciding the tab list time has stopped. */
	private static final long PAUSE_GRACE_MS = 30_000;
	private static final long SAVE_EVERY_MS = 15_000;

	private static boolean active = false;
	private static boolean paused = false;
	private static long remainingMs = 0;
	private static long lastTickAt = 0;
	private static long lastSaveAt = 0;

	/** Last time read from the tab list, and when it last changed. */
	private static long tabValueMs = -1;
	private static long tabGranularityMs = 60_000;
	private static long tabChangedAt = 0;
	private static boolean wasInSkyBlock = false;
	/** Whether the "few minutes left" warning was already shown for this flask. */
	private static boolean warned = false;

	private FlaskTimer() {
	}

	// ---------------------------------------------------------------- public state

	public static boolean isActive() {
		return active;
	}

	public static boolean isPaused() {
		return paused;
	}

	public static long remainingMs() {
		return remainingMs;
	}

	// ---------------------------------------------------------------- inputs

	/** Called every client tick. */
	public static void tick() {
		long now = System.currentTimeMillis();
		long elapsed = lastTickAt == 0 ? 0 : now - lastTickAt;
		lastTickAt = now;

		// Hypixel only counts the effect down while you are in SkyBlock, so do the same.
		if (!Hypixel.isInSkyBlock()) {
			wasInSkyBlock = false;
			return;
		}
		if (!wasInSkyBlock) {
			// Just joined or switched islands: give the tab list a fresh chance before judging a pause.
			wasInSkyBlock = true;
			tabChangedAt = now;
		}

		readTabList(now);

		if (active && !paused) {
			long before = remainingMs;
			remainingMs -= elapsed;
			if (remainingMs <= 0) {
				finish();
				return;
			}
			long threshold = Settings.warningMinutes * 60_000L;
			if (Settings.warningEnabled && !warned && before > threshold && remainingMs <= threshold) {
				warned = true;
				Alerts.showWarning(Settings.warningMinutes);
			}
		}

		if (active && now - lastSaveAt > SAVE_EVERY_MS) {
			save();
		}
	}

	/** You used an item. Starts a fresh 60 minutes if it was a Fiesta Flask and none is running. */
	public static void onItemUsed(ItemStack stack) {
		if (!Hypixel.isOnHypixel() || !Hypixel.FIESTA_FLASK_ID.equals(Hypixel.skyblockId(stack))) {
			return;
		}
		if (!active) {
			start(FULL_DURATION_MS, "drank a Fiesta Flask");
		}
	}

	/** A chat message arrived from the server. */
	public static void onChat(String text) {
		if (!Hypixel.isOnHypixel() || Hypixel.isOwnMessage(text)) {
			return;
		}
		if (active && CHAT_END.matcher(text).find()) {
			finish();
		} else if (!active && CHAT_START.matcher(text).find()) {
			start(FULL_DURATION_MS, "chat");
		}
	}

	/** An item in the /effects menu, which you opened yourself. */
	public static void onEffectsMenuItem(ItemStack stack) {
		String name = Hypixel.plain(stack.getHoverName());
		if (!name.toLowerCase(Locale.ROOT).contains("fiesta flask")) {
			return;
		}
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return;
		}
		for (Component line : lore.lines()) {
			String text = Hypixel.plain(line);
			if (text.startsWith("Remaining")) {
				long ms = Durations.parseClock(text);
				if (ms > 0) {
					if (!active) {
						start(ms, "/effects");
					} else {
						remainingMs = ms;
					}
					save();
				}
				return;
			}
		}
	}

	// ---------------------------------------------------------------- tab list

	private static void readTabList(long now) {
		String footer = TabListFooter.get();
		if (footer.isEmpty()) {
			return;
		}
		Matcher m = TAB_LINE.matcher(footer);
		if (!m.find()) {
			return;
		}
		String time = m.group("time");
		long value = Durations.parseUnits(time);
		if (value < 0) {
			return;
		}
		long granularity = Durations.granularity(time);

		if (value != tabValueMs) {
			boolean firstReading = tabValueMs < 0;
			tabValueMs = value;
			tabGranularityMs = granularity;
			tabChangedAt = now;
			if (!active) {
				start(Math.min(value + granularity - 1000, FULL_DURATION_MS), "tab list");
				return;
			}
			if (paused && !firstReading) {
				paused = false;
			}
		}

		if (!active) {
			return;
		}

		// Keep our own seconds inside the window the tab list allows, e.g. "59m" means 59:00 to 59:59.
		long low = tabValueMs;
		long high = Math.min(tabValueMs + tabGranularityMs - 1000, FULL_DURATION_MS);
		if (remainingMs < low) {
			remainingMs = low;
		} else if (remainingMs > high) {
			remainingMs = high;
		}

		// The tab list time hasn't moved for longer than one step: Hypixel has paused it.
		paused = now - tabChangedAt > tabGranularityMs + PAUSE_GRACE_MS;
	}

	// ---------------------------------------------------------------- start and stop

	public static void start(long durationMs, String reason) {
		active = true;
		paused = false;
		remainingMs = durationMs;
		tabValueMs = -1;
		warned = false;
		save();
		say("Fiesta Flask timer started (" + Durations.format(durationMs) + ", from " + reason + ").");
		FiestaFlaskTimerClient.LOGGER.info("Fiesta Flask timer started: {} ms from {}", durationMs, reason);
	}

	/** Developer test only: pretend a flask has this long left. */
	public static void debugSetRemaining(long ms) {
		remainingMs = ms;
	}

	public static void stop() {
		active = false;
		paused = false;
		remainingMs = 0;
		tabValueMs = -1;
		save();
	}

	private static void finish() {
		stop();
		Alerts.showEnd();
	}

	private static void say(String text) {
		Minecraft client = Minecraft.getInstance();
		if (client.player != null) {
			// Shown only in your own chat. Nothing is sent to the server.
			client.player.sendSystemMessage(Component.literal(Hypixel.OWN_PREFIX + " ").withStyle(ChatFormatting.GOLD)
					.append(Component.literal(text).withStyle(ChatFormatting.YELLOW)));
		}
	}

	// ---------------------------------------------------------------- saving

	private static Path file() {
		return SignalRecorder.configFolder().resolve("timer.properties");
	}

	public static void load() {
		Path file = file();
		if (!Files.exists(file)) {
			return;
		}
		Properties props = new Properties();
		try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			props.load(reader);
			active = Boolean.parseBoolean(props.getProperty("active", "false"));
			remainingMs = Long.parseLong(props.getProperty("remainingMs", "0"));
			if (remainingMs <= 0) {
				active = false;
			}
		} catch (IOException | NumberFormatException e) {
			FiestaFlaskTimerClient.LOGGER.warn("Could not read saved timer", e);
		}
	}

	private static void save() {
		lastSaveAt = System.currentTimeMillis();
		Properties props = new Properties();
		props.setProperty("active", Boolean.toString(active));
		props.setProperty("remainingMs", Long.toString(Math.max(0, remainingMs)));
		try {
			Files.createDirectories(file().getParent());
			try (var writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
				props.store(writer, "Fiesta Flask Timer: time left on your current flask");
			}
		} catch (IOException e) {
			FiestaFlaskTimerClient.LOGGER.warn("Could not save timer", e);
		}
	}
}
