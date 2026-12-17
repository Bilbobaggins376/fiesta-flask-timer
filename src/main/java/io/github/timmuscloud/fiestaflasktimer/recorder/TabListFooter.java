package io.github.timmuscloud.fiestaflasktimer.recorder;

import io.github.timmuscloud.fiestaflasktimer.Hypixel;
import net.minecraft.network.chat.Component;

/** Latest tab list footer text, captured by the tab list mixin. */
public final class TabListFooter {
	private static volatile String text = "";

	private TabListFooter() {
	}

	public static void set(Component footer) {
		text = Hypixel.plain(footer);
	}

	public static String get() {
		return text;
	}
}
