package io.github.timmuscloud.fiestaflasktimer;

import io.github.timmuscloud.fiestaflasktimer.recorder.SignalRecorder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Player settings, saved to config/fiestaflasktimer/settings.properties. */
public final class Settings {
	/** Warn this many minutes before the flask runs out. */
	public static int warningMinutes = 5;
	public static boolean warningEnabled = true;
	public static boolean soundEnabled = true;
	public static boolean hudVisible = true;
	/** Where the timer box sits, in GUI pixels from the top left. */
	public static int hudX = 4;
	public static int hudY = 4;
	/** Index into {@link #LABEL_COLOURS}. */
	public static int labelColour = 0;

	public static final String[] LABEL_COLOUR_NAMES = {"Gold", "Aqua", "Green", "Pink", "White"};
	public static final int[] LABEL_COLOURS = {0xFFFFAA00, 0xFF55FFFF, 0xFF55FF55, 0xFFFF55FF, 0xFFFFFFFF};

	public static int labelColourArgb() {
		return LABEL_COLOURS[Math.floorMod(labelColour, LABEL_COLOURS.length)];
	}

	public static String labelColourName() {
		return LABEL_COLOUR_NAMES[Math.floorMod(labelColour, LABEL_COLOUR_NAMES.length)];
	}

	private Settings() {
	}

	private static Path file() {
		return SignalRecorder.configFolder().resolve("settings.properties");
	}

	public static void load() {
		if (!Files.exists(file())) {
			return;
		}
		Properties props = new Properties();
		try (var reader = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) {
			props.load(reader);
			warningEnabled = Boolean.parseBoolean(props.getProperty("warningEnabled", "true"));
			soundEnabled = Boolean.parseBoolean(props.getProperty("soundEnabled", "true"));
			warningMinutes = Math.max(1, Math.min(59, Integer.parseInt(props.getProperty("warningMinutes", "5"))));
			hudVisible = Boolean.parseBoolean(props.getProperty("hudVisible", "true"));
			hudX = Integer.parseInt(props.getProperty("hudX", "4"));
			hudY = Integer.parseInt(props.getProperty("hudY", "4"));
			labelColour = Integer.parseInt(props.getProperty("labelColour", "0"));
		} catch (IOException | NumberFormatException e) {
			FiestaFlaskTimerClient.LOGGER.warn("Could not read settings", e);
		}
	}

	public static void save() {
		Properties props = new Properties();
		props.setProperty("warningEnabled", Boolean.toString(warningEnabled));
		props.setProperty("soundEnabled", Boolean.toString(soundEnabled));
		props.setProperty("warningMinutes", Integer.toString(warningMinutes));
		props.setProperty("hudVisible", Boolean.toString(hudVisible));
		props.setProperty("hudX", Integer.toString(hudX));
		props.setProperty("hudY", Integer.toString(hudY));
		props.setProperty("labelColour", Integer.toString(labelColour));
		try {
			Files.createDirectories(file().getParent());
			try (var writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
				props.store(writer, "Fiesta Flask Timer settings");
			}
		} catch (IOException e) {
			FiestaFlaskTimerClient.LOGGER.warn("Could not save settings", e);
		}
	}
}
