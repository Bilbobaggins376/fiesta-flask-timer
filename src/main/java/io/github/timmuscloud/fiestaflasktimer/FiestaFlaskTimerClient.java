package io.github.timmuscloud.fiestaflasktimer;

import io.github.timmuscloud.fiestaflasktimer.recorder.SignalRecorder;
import io.github.timmuscloud.fiestaflasktimer.timer.Alerts;
import io.github.timmuscloud.fiestaflasktimer.timer.FlaskTimer;
import io.github.timmuscloud.fiestaflasktimer.timer.TimerHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.Slot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

/**
 * Client entrypoint for Fiesta Flask Timer.
 *
 * Hypixel rules this mod follows: it is client side only, never sends packets,
 * chat or commands to the server, and never automates any player action. It only
 * reads what the game already received and draws a timer on screen.
 */
public class FiestaFlaskTimerClient implements ClientModInitializer {
	public static final String MOD_ID = "fiestaflasktimer";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static int ticks = 0;
	/** A screen to open on the next tick (commands can't open one directly while chat is closing). */
	private static net.minecraft.client.gui.screens.Screen pendingScreen = null;

	public static void openNextTick(net.minecraft.client.gui.screens.Screen screen) {
		pendingScreen = screen;
	}

	@Override
	public void onInitializeClient() {
		Settings.load();
		SignalRecorder.register();
		FlaskTimer.load();
		TimerHud.register();
		Alerts.register();

		ClientReceiveMessageEvents.GAME.register((message, actionBar) -> {
			if (!actionBar) {
				FlaskTimer.onChat(Hypixel.plain(message));
			}
		});
		ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> FlaskTimer.onChat(Hypixel.plain(message)));

		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (level.isClientSide()) {
				FlaskTimer.onItemUsed(player.getItemInHand(hand));
			}
			return InteractionResult.PASS;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (pendingScreen != null) {
				client.gui.setScreen(pendingScreen);
				pendingScreen = null;
			}
			FlaskTimer.tick();
			if (++ticks % 10 == 0) {
				readEffectsMenu(SignalRecorder.openScreen());
			}
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> FiestaTimerCommand.register(dispatcher));
		LOGGER.info("Fiesta Flask Timer loaded");
	}

	/** If you have /effects open, read the Fiesta Flask's exact time left from it. */
	private static void readEffectsMenu(Screen screen) {
		if (!(screen instanceof AbstractContainerScreen<?> container) || !Hypixel.isOnHypixel()) {
			return;
		}
		if (!Hypixel.plain(screen.getTitle()).toLowerCase(Locale.ROOT).contains("active effects")) {
			return;
		}
		for (Slot slot : container.getMenu().slots) {
			if (!slot.getItem().isEmpty()) {
				FlaskTimer.onEffectsMenuItem(slot.getItem());
			}
		}
	}
}
