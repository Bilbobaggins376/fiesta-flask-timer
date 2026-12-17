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
		} catch (IOException | NumberFormatException e) {
			FiestaFlaskTimerClient.LOGGER.warn("Could not read settings", e);
		}
	}

	public static void save() {
		Properties props = new Properties();
		props.setProperty("warningEnabled", Boolean.toString(warningEnabled));
		props.setProperty("soundEnabled", Boolean.toString(soundEnabled));
		props.setProperty("warningMinutes", Integer.toString(warningMinutes));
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
