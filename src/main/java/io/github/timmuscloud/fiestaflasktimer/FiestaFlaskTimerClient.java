package io.github.timmuscloud.fiestaflasktimer;

import io.github.timmuscloud.fiestaflasktimer.recorder.SignalRecorder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

	@Override
	public void onInitializeClient() {
		SignalRecorder.register();
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> FiestaTimerCommand.register(dispatcher));
		LOGGER.info("Fiesta Flask Timer loaded");
	}
}
