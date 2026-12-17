package io.github.timmuscloud.fiestaflasktimer;

import com.mojang.brigadier.CommandDispatcher;
import io.github.timmuscloud.fiestaflasktimer.recorder.SignalRecorder;
import io.github.timmuscloud.fiestaflasktimer.recorder.TabListFooter;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.timmuscloud.fiestaflasktimer.screen.MoveHudScreen;
import io.github.timmuscloud.fiestaflasktimer.screen.SettingsScreen;
import io.github.timmuscloud.fiestaflasktimer.timer.Alerts;
import io.github.timmuscloud.fiestaflasktimer.timer.Durations;
import io.github.timmuscloud.fiestaflasktimer.timer.FlaskTimer;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

/** /fiestatimer: a client-side command. It runs in your game only and is never sent to Hypixel. */
public final class FiestaTimerCommand {
	private FiestaTimerCommand() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		LiteralArgumentBuilder<FabricClientCommandSource> root = literal("fiestatimer");
		if (Hypixel.TEST_MODE) {
			// Developer test commands, only in ./gradlew runClient. They fake what Hypixel's tab list would show.
			root.then(literal("debug")
					.then(literal("tab30").executes(ctx -> fakeFooter("Fiesta Flask I: 30m")))
					.then(literal("tab29").executes(ctx -> fakeFooter("Fiesta Flask I: 29m")))
					.then(literal("tabclear").executes(ctx -> fakeFooter("")))
					.then(literal("end").executes(ctx -> {
						FlaskTimer.debugSetRemaining(5_000);
						return 1;
					}))
					.then(literal("nearwarning").executes(ctx -> {
						FlaskTimer.debugSetRemaining(Settings.warningMinutes * 60_000L + 3_000);
						return 1;
					})));
		}
		dispatcher.register(root
				.executes(ctx -> {
					if (FlaskTimer.isActive()) {
						reply(ctx.getSource(), "Fiesta Flask: " + Durations.format(FlaskTimer.remainingMs()) + " left"
								+ (FlaskTimer.isPaused() ? " (paused, no Mining Fiesta)" : "") + ".");
					} else {
						reply(ctx.getSource(), "No Fiesta Flask timer running. Commands: settings, move, show, hide, reset, start, stop, test, warning, sound, recorder.");
					}
					return 1;
				})
				.then(literal("start").executes(ctx -> {
					FlaskTimer.start(FlaskTimer.FULL_DURATION_MS, "/fiestatimer start");
					return 1;
				}))
				.then(literal("settings").executes(ctx -> {
					FiestaFlaskTimerClient.openNextTick(new SettingsScreen(null));
					return 1;
				}))
				.then(literal("move").executes(ctx -> {
					FiestaFlaskTimerClient.openNextTick(new MoveHudScreen(null));
					return 1;
				}))
				.then(literal("show").executes(ctx -> {
					Settings.hudVisible = true;
					Settings.save();
					reply(ctx.getSource(), "Timer box shown.");
					return 1;
				}))
				.then(literal("hide").executes(ctx -> {
					Settings.hudVisible = false;
					Settings.save();
					reply(ctx.getSource(), "Timer box hidden. The pop-ups still work. /fiestatimer show brings it back.");
					return 1;
				}))
				.then(literal("reset").executes(ctx -> {
					Settings.hudX = 4;
					Settings.hudY = 4;
					Settings.save();
					reply(ctx.getSource(), "Timer box moved back to the top left.");
					return 1;
				}))
				.then(literal("test")
						.then(literal("end").executes(ctx -> {
							Alerts.showEnd();
							return 1;
						}))
						.then(literal("warning").executes(ctx -> {
							Alerts.showWarning(Settings.warningMinutes);
							return 1;
						})))
				.then(literal("warning")
						.then(literal("on").executes(ctx -> {
							Settings.warningEnabled = true;
							Settings.save();
							reply(ctx.getSource(), "You'll get a warning " + Settings.warningMinutes + " minutes before the flask runs out.");
							return 1;
						}))
						.then(literal("off").executes(ctx -> {
							Settings.warningEnabled = false;
							Settings.save();
							reply(ctx.getSource(), "Warning turned off.");
							return 1;
						})))
				.then(literal("sound")
						.then(literal("on").executes(ctx -> {
							Settings.soundEnabled = true;
							Settings.save();
							reply(ctx.getSource(), "Alert sounds on.");
							return 1;
						}))
						.then(literal("off").executes(ctx -> {
							Settings.soundEnabled = false;
							Settings.save();
							reply(ctx.getSource(), "Alert sounds off.");
							return 1;
						})))
				.then(literal("stop").executes(ctx -> {
					FlaskTimer.stop();
					reply(ctx.getSource(), "Timer stopped.");
					return 1;
				}))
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

	private static int fakeFooter(String line) {
		TabListFooter.set(Component.literal(line.isEmpty() ? "" : "Active Effects\n " + line + "\nYou have 1 non-god effects."));
		return 1;
	}

	private static void reply(FabricClientCommandSource source, String text) {
		source.sendFeedback(Component.literal(Hypixel.OWN_PREFIX + " ").withStyle(ChatFormatting.GOLD)
				.append(Component.literal(text).withStyle(ChatFormatting.YELLOW)));
	}
}
