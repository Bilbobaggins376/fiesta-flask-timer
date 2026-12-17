package io.github.timmuscloud.fiestaflasktimer.timer;

import io.github.timmuscloud.fiestaflasktimer.FiestaFlaskTimerClient;
import io.github.timmuscloud.fiestaflasktimer.Hypixel;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** The on-screen timer box (task 9). Shows only while a flask is active and you are in SkyBlock. */
public final class TimerHud {
	private static final int GOLD = 0xFFFFAA00;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREY = 0xFFAAAAAA;
	private static final int RED = 0xFFFF5555;
	private static final int BACKGROUND = 0x90000000;
	private static final int PADDING = 4;

	/** Where the box sits, in GUI pixels from the top left. Task 15 makes this draggable. */
	public static int x = 4;
	public static int y = 4;

	private TimerHud() {
	}

	public static void register() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.SCOREBOARD,
				Identifier.fromNamespaceAndPath(FiestaFlaskTimerClient.MOD_ID, "timer"),
				TimerHud::draw);
	}

	private static void draw(GuiGraphicsExtractor graphics) {
		if (!FlaskTimer.isActive() || !Hypixel.isInSkyBlock()) {
			return;
		}
		Font font = Minecraft.getInstance().font;
		String label = "Fiesta Flask ";
		String time = Durations.format(FlaskTimer.remainingMs());
		String suffix = FlaskTimer.isPaused() ? " (paused)" : "";
		int timeColour = FlaskTimer.isPaused() ? GREY : (FlaskTimer.remainingMs() < 5 * 60_000L ? RED : WHITE);

		int width = font.width(label) + font.width(time) + font.width(suffix) + PADDING * 2;
		int height = font.lineHeight + PADDING * 2 - 1;
		graphics.fill(x, y, x + width, y + height, BACKGROUND);

		int textX = x + PADDING;
		int textY = y + PADDING;
		graphics.text(font, label, textX, textY, GOLD, true);
		textX += font.width(label);
		graphics.text(font, time, textX, textY, timeColour, true);
		textX += font.width(time);
		if (!suffix.isEmpty()) {
			graphics.text(font, suffix, textX, textY, GREY, true);
		}
	}
}
