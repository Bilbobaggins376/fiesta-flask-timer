package io.github.timmuscloud.fiestaflasktimer.timer;

import io.github.timmuscloud.fiestaflasktimer.FiestaFlaskTimerClient;
import io.github.timmuscloud.fiestaflasktimer.Hypixel;
import io.github.timmuscloud.fiestaflasktimer.Settings;
import io.github.timmuscloud.fiestaflasktimer.screen.MoveHudScreen;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** The on-screen timer box (task 9). Shows only while a flask is active and you are in SkyBlock. */
public final class TimerHud {
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREY = 0xFFAAAAAA;
	private static final int RED = 0xFFFF5555;
	private static final int BACKGROUND = 0x90000000;
	private static final int PADDING = 4;

	private TimerHud() {
	}

	public static void register() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.SCOREBOARD,
				Identifier.fromNamespaceAndPath(FiestaFlaskTimerClient.MOD_ID, "timer"),
				(graphics, deltaTracker) -> draw(graphics));
	}

	private static void draw(GuiGraphicsExtractor graphics) {
		if (!Settings.hudVisible || !FlaskTimer.isActive() || !Hypixel.isInSkyBlock()) {
			return;
		}
		// The move screen draws its own copy of the box.
		if (Minecraft.getInstance().gui.screen() instanceof MoveHudScreen) {
			return;
		}
		long remaining = FlaskTimer.remainingMs();
		drawBox(graphics, Durations.format(remaining), FlaskTimer.isPaused(), remaining < Settings.warningMinutes * 60_000L);
	}

	/** Width of the box for this time text. */
	public static int width(String time, boolean paused) {
		Font font = Minecraft.getInstance().font;
		return font.width("Fiesta Flask ") + font.width(time) + (paused ? font.width(" (paused)") : 0) + PADDING * 2;
	}

	public static int height() {
		return Minecraft.getInstance().font.lineHeight + PADDING * 2 - 1;
	}

	/** Where the box goes, kept fully on screen even if the window got smaller. */
	public static int clampX(GuiGraphicsExtractor graphics, int boxWidth) {
		return Math.max(0, Math.min(Settings.hudX, graphics.guiWidth() - boxWidth));
	}

	public static int clampY(GuiGraphicsExtractor graphics) {
		return Math.max(0, Math.min(Settings.hudY, graphics.guiHeight() - height()));
	}

	public static void drawBox(GuiGraphicsExtractor graphics, String time, boolean paused, boolean low) {
		Font font = Minecraft.getInstance().font;
		String label = "Fiesta Flask ";
		int width = width(time, paused);
		int x = clampX(graphics, width);
		int y = clampY(graphics);
		graphics.fill(x, y, x + width, y + height(), BACKGROUND);

		int textX = x + PADDING;
		int textY = y + PADDING;
		graphics.text(font, label, textX, textY, Settings.labelColourArgb(), true);
		textX += font.width(label);
		graphics.text(font, time, textX, textY, paused ? GREY : (low ? RED : WHITE), true);
		textX += font.width(time);
		if (paused) {
			graphics.text(font, " (paused)", textX, textY, GREY, true);
		}
	}
}
