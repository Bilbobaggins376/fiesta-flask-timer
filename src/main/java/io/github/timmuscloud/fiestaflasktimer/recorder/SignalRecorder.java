package io.github.timmuscloud.fiestaflasktimer.recorder;

import io.github.timmuscloud.fiestaflasktimer.FiestaFlaskTimerClient;
import io.github.timmuscloud.fiestaflasktimer.Hypixel;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Recorder mode (task 4). Saves any chat, tab list, sidebar or /effects menu line that mentions
 * the Fiesta Flask or a Mining Fiesta to a text file, so we can learn the exact wording Hypixel uses.
 *
 * It only reads what the game already received. It never sends anything to the server.
 */
public final class SignalRecorder {
	/** Words that make a line worth saving. */
	private static final Pattern KEYWORDS = Pattern.compile("fiesta|flask|active effects|non-god effect", Pattern.CASE_INSENSITIVE);
	/** After you use a Fiesta Flask, save every server message for this long to catch the "you drank it" text. */
	private static final long CAPTURE_WINDOW_MS = 15_000;
	private static final int SCAN_EVERY_TICKS = 20;
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

	/** Off by default for players. Turn on with /fiestatimer recorder on when testing. */
	private static boolean enabled = false;
	private static long captureUntil = 0;
	private static int tickCounter = 0;
	private static final Set<String> lastLines = new HashSet<>();
	private static Screen lastScannedScreen = null;
	private static boolean announcedThisSession = false;
	/** The menu currently open, tracked through Fabric's screen events. */
	private static Screen openScreen = null;

	private SignalRecorder() {
	}

	public static void register() {
		loadSettings();

		ClientReceiveMessageEvents.GAME.register((message, overlay) -> onServerMessage(message, overlay));
		ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> onServerMessage(message, false));

		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (level.isClientSide()) {
				onItemUsed(player.getItemInHand(hand));
			}
			return InteractionResult.PASS;
		});

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			openScreen = screen;
			ScreenEvents.remove(screen).register(removed -> {
				if (openScreen == removed) {
					openScreen = null;
				}
			});
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (++tickCounter % SCAN_EVERY_TICKS == 0) {
				scan(client);
			}
		});
	}

	// ---------------------------------------------------------------- events

	private static void onServerMessage(Component message, boolean actionBar) {
		if (!active()) {
			return;
		}
		String text = Hypixel.plain(message);
		if (text.isBlank() || Hypixel.isOwnMessage(text)) {
			return;
		}
		boolean inWindow = System.currentTimeMillis() < captureUntil;
		if (KEYWORDS.matcher(text).find() || (inWindow && !actionBar)) {
			write((actionBar ? "ACTION BAR" : "CHAT") + (inWindow ? " (after flask use)" : ""), text);
		}
	}

	private static void onItemUsed(ItemStack stack) {
		if (!active() || !Hypixel.FIESTA_FLASK_ID.equals(Hypixel.skyblockId(stack))) {
			return;
		}
		captureUntil = System.currentTimeMillis() + CAPTURE_WINDOW_MS;
		write("USED ITEM", Hypixel.plain(stack.getHoverName()) + " (id " + Hypixel.FIESTA_FLASK_ID + ")");
		for (String line : lore(stack)) {
			write("USED ITEM LORE", line);
		}
		say("Saw you use a Fiesta Flask. Recording messages for 15 seconds.");
	}

	private static void scan(Minecraft client) {
		if (!active() || client.player == null) {
			return;
		}
		if (!announcedThisSession) {
			announcedThisSession = true;
			say("Recorder is on. Lines about the Fiesta Flask are saved to " + recordingsFolder() + ". Type /fiestatimer recorder off to stop.");
		}

		Set<String> current = new HashSet<>();
		List<String[]> found = new ArrayList<>();

		// Tab list player entries (Hypixel puts its info widgets here).
		ClientPacketListener connection = client.getConnection();
		if (connection != null) {
			for (PlayerInfo info : connection.getListedOnlinePlayers()) {
				String line = Hypixel.plain(info.getTabListDisplayName()).strip();
				if (!line.isEmpty()) {
					found.add(new String[]{"TAB LIST", line});
				}
			}
		}

		// Tab list footer (where Hypixel lists active effects).
		for (String line : TabListFooter.get().split("\n")) {
			if (!line.isBlank()) {
				found.add(new String[]{"TAB FOOTER", line.strip()});
			}
		}

		// Sidebar scoreboard (events such as a Mining Fiesta can show here).
		if (client.level != null) {
			Scoreboard scoreboard = client.level.getScoreboard();
			Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
			if (sidebar != null) {
				for (PlayerScoreEntry entry : scoreboard.listPlayerScores(sidebar)) {
					if (entry.isHidden()) {
						continue;
					}
					PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
					String line = Hypixel.plain(PlayerTeam.formatNameForTeam(team, entry.ownerName())).strip();
					if (!line.isEmpty()) {
						found.add(new String[]{"SIDEBAR", line});
					}
				}
			}
		}

		for (String[] item : found) {
			if (KEYWORDS.matcher(item[1]).find()) {
				String key = item[0] + "|" + item[1];
				current.add(key);
				if (!lastLines.contains(key)) {
					write(item[0], item[1]);
				}
			}
		}
		lastLines.clear();
		lastLines.addAll(current);

		scanEffectsMenu(openScreen);
	}

	/** When you open /effects yourself, save the Fiesta Flask entry and its lore once. */
	private static void scanEffectsMenu(Screen screen) {
		if (!(screen instanceof AbstractContainerScreen<?> container)) {
			lastScannedScreen = null;
			return;
		}
		if (screen == lastScannedScreen) {
			return;
		}
		String title = Hypixel.plain(screen.getTitle());
		if (!title.toLowerCase(Locale.ROOT).contains("effects")) {
			return;
		}
		boolean any = false;
		for (Slot slot : container.getMenu().slots) {
			ItemStack stack = slot.getItem();
			if (stack.isEmpty()) {
				continue;
			}
			String name = Hypixel.plain(stack.getHoverName());
			if (KEYWORDS.matcher(name).find() || Hypixel.FIESTA_FLASK_ID.equals(Hypixel.skyblockId(stack))) {
				write("EFFECTS MENU [" + title + "]", name);
				for (String line : lore(stack)) {
					write("EFFECTS MENU LORE", line);
				}
				any = true;
			}
		}
		// Hypixel fills the menu a moment after it opens, so only stop scanning once something was found.
		if (any) {
			lastScannedScreen = screen;
		}
	}

	// ---------------------------------------------------------------- helpers

	private static boolean active() {
		return enabled && Hypixel.isOnHypixel();
	}

	private static List<String> lore(ItemStack stack) {
		List<String> lines = new ArrayList<>();
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore != null) {
			for (Component line : lore.lines()) {
				lines.add(Hypixel.plain(line));
			}
		}
		return lines;
	}

	private static void write(String source, String text) {
		String line = "[" + LocalTime.now().format(TIME) + "] " + source + ": " + text.replace("\n", " / ") + System.lineSeparator();
		try {
			Path folder = recordingsFolder();
			Files.createDirectories(folder);
			Files.writeString(folder.resolve(LocalDate.now() + ".log"), line, StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			FiestaFlaskTimerClient.LOGGER.warn("Could not write recording", e);
		}
	}

	private static void say(String text) {
		Minecraft client = Minecraft.getInstance();
		if (client.player != null) {
			// Shown only in your own chat. Nothing is sent to the server.
			client.player.sendSystemMessage(Component.literal("[Fiesta Timer] ").withStyle(ChatFormatting.GOLD)
					.append(Component.literal(text).withStyle(ChatFormatting.YELLOW)));
		}
	}

	/** The menu that is open right now, or null. */
	public static Screen openScreen() {
		return openScreen;
	}

	public static Path configFolder() {
		return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve(FiestaFlaskTimerClient.MOD_ID);
	}

	public static Path recordingsFolder() {
		return configFolder().resolve("recordings");
	}

	// ---------------------------------------------------------------- settings

	public static boolean isEnabled() {
		return enabled;
	}

	public static void setEnabled(boolean value) {
		enabled = value;
		announcedThisSession = true;
		saveSettings();
	}

	private static Path settingsFile() {
		return configFolder().resolve("recorder.properties");
	}

	private static void loadSettings() {
		Path file = settingsFile();
		if (!Files.exists(file)) {
			return;
		}
		Properties props = new Properties();
		try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			props.load(reader);
			enabled = Boolean.parseBoolean(props.getProperty("enabled", "false"));
		} catch (IOException e) {
			FiestaFlaskTimerClient.LOGGER.warn("Could not read recorder settings", e);
		}
	}

	private static void saveSettings() {
		Properties props = new Properties();
		props.setProperty("enabled", Boolean.toString(enabled));
		try {
			Files.createDirectories(configFolder());
			try (var writer = Files.newBufferedWriter(settingsFile(), StandardCharsets.UTF_8)) {
				props.store(writer, "Fiesta Flask Timer recorder");
			}
		} catch (IOException e) {
			FiestaFlaskTimerClient.LOGGER.warn("Could not save recorder settings", e);
		}
	}
}
