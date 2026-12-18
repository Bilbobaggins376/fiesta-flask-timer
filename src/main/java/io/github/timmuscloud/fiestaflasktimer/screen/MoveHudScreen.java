package io.github.timmuscloud.fiestaflasktimer.screen;

import io.github.timmuscloud.fiestaflasktimer.Settings;
import io.github.timmuscloud.fiestaflasktimer.timer.Durations;
import io.github.timmuscloud.fiestaflasktimer.timer.FlaskTimer;
import io.github.timmuscloud.fiestaflasktimer.timer.TimerHud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Task 15: drag the timer box to wherever you want it. */
public class MoveHudScreen extends Screen {
	private final Screen parent;
	private boolean dragging = false;
	private double grabX;
	private double grabY;

	public MoveHudScreen(Screen parent) {
		super(Component.literal("Move the Fiesta Flask timer"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int y = this.height - 28;
		addRenderableWidget(Button.builder(Component.literal("Reset position"), b -> {
			Settings.hudX = 4;
			Settings.hudY = 4;
		}).bounds(this.width / 2 - 154, y, 150, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(this.width / 2 + 4, y, 150, 20).build());
	}

	private String previewTime() {
		return FlaskTimer.isActive() ? Durations.format(FlaskTimer.remainingMs()) : "60:00";
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, Component.literal("Drag the timer box where you want it"), this.width / 2, this.height / 2 - 10, 0xFFFFFFFF);
		graphics.centeredText(this.font, Component.literal("Press Done or Esc when you're finished"), this.width / 2, this.height / 2 + 4, 0xFFAAAAAA);
		String time = previewTime();
		TimerHud.drawBox(graphics, time, false, false);
		// Outline so you can see what to grab.
		int w = TimerHud.width(time, false);
		int x = TimerHud.clampX(graphics, w);
		int y = TimerHud.clampY(graphics);
		graphics.outline(x - 1, y - 1, w + 2, TimerHud.height() + 2, dragging ? 0xFFFFFF55 : 0xFFFFFFFF);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		int w = TimerHud.width(previewTime(), false);
		int x = Math.max(0, Math.min(Settings.hudX, this.width - w));
		int y = Math.max(0, Math.min(Settings.hudY, this.height - TimerHud.height()));
		if (event.button() == 0 && event.x() >= x && event.x() <= x + w && event.y() >= y && event.y() <= y + TimerHud.height()) {
			dragging = true;
			grabX = event.x() - x;
			grabY = event.y() - y;
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging) {
			int w = TimerHud.width(previewTime(), false);
			Settings.hudX = (int) Math.max(0, Math.min(this.width - w, event.x() - grabX));
			Settings.hudY = (int) Math.max(0, Math.min(this.height - TimerHud.height(), event.y() - grabY));
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = false;
		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		Settings.save();
		this.minecraft.gui.setScreen(parent);
	}
}
