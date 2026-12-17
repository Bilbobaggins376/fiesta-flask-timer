package io.github.timmuscloud.fiestaflasktimer.timer;

import io.github.timmuscloud.fiestaflasktimer.FiestaFlaskTimerClient;
import io.github.timmuscloud.fiestaflasktimer.Hypixel;
import io.github.timmuscloud.fiestaflasktimer.Settings;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

/**
 * The pop-ups (tasks 11 and 12): a big title in the middle of the screen, a sound and a chat line.
 * Everything here happens only on your own screen.
 */
public final class Alerts {
	private static final long END_SHOW_MS = 6_000;
	private static final long WARNING_SHOW_MS = 3_500;
	private static final long FADE_MS = 600;

	private static String title = "";
	private static String subtitle = "";
	private static int titleColour = 0xFFFFAA00;
	private static long shownAt = 0;
	private static long showFor = 0;

	private Alerts() {
	}

	public static void register() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.TITLE_AND_SUBTITLE,
				Identifier.fromNamespaceAndPath(FiestaFlaskTimerClient.MOD_ID, "alert"),
				Alerts::draw);
	}

	/** The flask has run out. */
	public static void showEnd() {
		show("Fiesta Flask over!", "Drink another to keep the Mining Fortune bonus", 0xFFFF5555, END_SHOW_MS);
		chat("Your Fiesta Flask has run out.", ChatFormatting.RED);
		if (Settings.soundEnabled) {
			Minecraft client = Minecraft.getInstance();
			client.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.PLAYER_LEVELUP), 1.0f, 1.0f));
			client.getSoundManager().playDelayed(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 1.5f, 1.0f), 8);
			client.getSoundManager().playDelayed(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 1.5f, 1.0f), 16);
		}
	}

	/** A few minutes left. */
	public static void showWarning(int minutes) {
		String left = minutes + (minutes == 1 ? " minute" : " minutes") + " left";
		show("Fiesta Flask: " + left, "", 0xFFFFAA00, WARNING_SHOW_MS);
		chat("Your Fiesta Flask has " + left + ".", ChatFormatting.YELLOW);
		if (Settings.soundEnabled) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 1.0f, 1.0f));
		}
	}

	private static void show(String newTitle, String newSubtitle, int colour, long duration) {
		title = newTitle;
		subtitle = newSubtitle;
		titleColour = colour;
		shownAt = System.currentTimeMillis();
		showFor = duration;
	}

	private static void chat(String text, ChatFormatting colour) {
		Minecraft client = Minecraft.getInstance();
		if (client.player != null) {
			// Shown only in your own chat. Nothing is sent to the server.
			client.player.sendSystemMessage(Component.literal(Hypixel.OWN_PREFIX + " ").withStyle(ChatFormatting.GOLD)
					.append(Component.literal(text).withStyle(colour)));
		}
	}

	private static void draw(GuiGraphicsExtractor graphics) {
		long age = System.currentTimeMillis() - shownAt;
		if (title.isEmpty() || age > showFor) {
			return;
		}
		// Fade in and out.
		float alpha = Math.min(1f, Math.min(age, showFor - age) / (float) FADE_MS);
		if (alpha <= 0.05f) {
			return;
		}
		int a = (int) (alpha * 255) << 24;

		Font font = Minecraft.getInstance().font;
		int centreX = graphics.guiWidth() / 2;
		int centreY = graphics.guiHeight() / 2;

		graphics.pose().pushMatrix();
		graphics.pose().translate(centreX, centreY - 40);
		int w = font.width(title);
		// Three times normal size, but never wider than the screen.
		float scale = Math.min(3f, (graphics.guiWidth() - 20) / (float) w);
		graphics.pose().scale(scale, scale);
		graphics.text(font, title, -w / 2, -font.lineHeight / 2, a | (titleColour & 0xFFFFFF), true);
		graphics.pose().popMatrix();

		if (!subtitle.isEmpty()) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(centreX, centreY - 12);
			int sw = font.width(subtitle);
			float subScale = Math.min(1.5f, (graphics.guiWidth() - 20) / (float) sw);
			graphics.pose().scale(subScale, subScale);
			graphics.text(font, subtitle, -sw / 2, -font.lineHeight / 2, a | 0xFFFFFF, true);
			graphics.pose().popMatrix();
		}
	}
}
