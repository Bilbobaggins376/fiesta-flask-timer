package io.github.timmuscloud.fiestaflasktimer.screen;

import io.github.timmuscloud.fiestaflasktimer.Settings;
import io.github.timmuscloud.fiestaflasktimer.timer.Alerts;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Task 14: the settings screen. Opens with /fiestatimer settings or from Mod Menu. */
public class SettingsScreen extends Screen {
	private static final int[] WARNING_CHOICES = {1, 2, 3, 5, 10, 15};

	private final Screen parent;

	public SettingsScreen(Screen parent) {
		super(Component.literal("Fiesta Flask Timer settings"));
		this.parent = parent;
	}

	private static String onOff(boolean value) {
		return value ? "ON" : "OFF";
	}

	@Override
	protected void init() {
		int left = this.width / 2 - 154;
		int right = this.width / 2 + 4;
		int y = this.height / 6 + 10;

		addRenderableWidget(Button.builder(Component.literal("Show timer: " + onOff(Settings.hudVisible)), b -> {
			Settings.hudVisible = !Settings.hudVisible;
			b.setMessage(Component.literal("Show timer: " + onOff(Settings.hudVisible)));
		}).bounds(left, y, 150, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Label colour: " + Settings.labelColourName()), b -> {
			Settings.labelColour = (Settings.labelColour + 1) % Settings.LABEL_COLOURS.length;
			b.setMessage(Component.literal("Label colour: " + Settings.labelColourName()));
		}).bounds(right, y, 150, 20).build());

		y += 24;
		addRenderableWidget(Button.builder(Component.literal("Warning: " + onOff(Settings.warningEnabled)), b -> {
			Settings.warningEnabled = !Settings.warningEnabled;
			b.setMessage(Component.literal("Warning: " + onOff(Settings.warningEnabled)));
		}).bounds(left, y, 150, 20).build());
		addRenderableWidget(Button.builder(Component.literal(warningLabel()), b -> {
			Settings.warningMinutes = nextWarningChoice(Settings.warningMinutes);
			b.setMessage(Component.literal(warningLabel()));
		}).bounds(right, y, 150, 20).build());

		y += 24;
		addRenderableWidget(Button.builder(Component.literal("Sounds: " + onOff(Settings.soundEnabled)), b -> {
			Settings.soundEnabled = !Settings.soundEnabled;
			b.setMessage(Component.literal("Sounds: " + onOff(Settings.soundEnabled)));
		}).bounds(left, y, 150, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Move timer box..."),
				b -> this.minecraft.gui.setScreen(new MoveHudScreen(this))).bounds(right, y, 150, 20).build());

		y += 24;
		addRenderableWidget(Button.builder(Component.literal("Test warning"), b -> Alerts.showWarning(Settings.warningMinutes))
				.bounds(left, y, 150, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Test end pop-up"), b -> Alerts.showEnd())
				.bounds(right, y, 150, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
	}

	private static String warningLabel() {
		return "Warn at: " + Settings.warningMinutes + " min left";
	}

	private static int nextWarningChoice(int current) {
		for (int choice : WARNING_CHOICES) {
			if (choice > current) {
				return choice;
			}
		}
		return WARNING_CHOICES[0];
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		Settings.save();
		this.minecraft.gui.setScreen(parent);
	}
}
