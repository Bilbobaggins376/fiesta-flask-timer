package io.github.timmuscloud.fiestaflasktimer;

import com.mojang.brigadier.CommandDispatcher;
import io.github.timmuscloud.fiestaflasktimer.recorder.SignalRecorder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/** /fiestatimer: a client-side command. It runs in your game only and is never sent to Hypixel. */
public final class FiestaTimerCommand {
	private FiestaTimerCommand() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(literal("fiestatimer")
				.then(literal("recorder")
						.then(literal("on").executes(ctx -> {
							SignalRecorder.setEnabled(true);
							reply(ctx.getSource(), "Recorder is on. Files go to " + SignalRecorder.recordingsFolder());
							return 1;
						}))
						.then(literal("off").executes(ctx -> {
							SignalRecorder.setEnabled(false);
							reply(ctx.getSource(), "Recorder is off.");
							return 1;
						}))
						.executes(ctx -> {
							reply(ctx.getSource(), "Recorder is " + (SignalRecorder.isEnabled() ? "on" : "off")
									+ ". Files go to " + SignalRecorder.recordingsFolder());
							return 1;
						})));
	}

	private static void reply(FabricClientCommandSource source, String text) {
		source.sendFeedback(Component.literal("[Fiesta Timer] ").withStyle(ChatFormatting.GOLD)
				.append(Component.literal(text).withStyle(ChatFormatting.YELLOW)));
	}
}
