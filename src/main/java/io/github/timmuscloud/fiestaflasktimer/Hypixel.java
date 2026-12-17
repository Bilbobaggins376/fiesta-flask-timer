package io.github.timmuscloud.fiestaflasktimer;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;

import java.util.Locale;

/** Small read-only helpers for working with Hypixel SkyBlock data the client already has. */
public final class Hypixel {
	public static final String FIESTA_FLASK_ID = "FIESTA_FLASK";

	private Hypixel() {
	}

	/** True when connected to a Hypixel server (any lobby). */
	public static boolean isOnHypixel() {
		ServerData server = Minecraft.getInstance().getCurrentServer();
		if (server == null || server.ip == null) {
			return false;
		}
		String ip = server.ip.toLowerCase(Locale.ROOT);
		return ip.contains("hypixel.net") || ip.contains("hypixel.io");
	}

	/** True when on Hypixel and the sidebar title says SKYBLOCK (shown on every SkyBlock island). */
	public static boolean isInSkyBlock() {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || !isOnHypixel()) {
			return false;
		}
		Objective sidebar = client.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
		return sidebar != null && plain(sidebar.getDisplayName()).toUpperCase(Locale.ROOT).contains("SKYBLOCK");
	}

	/** Plain text of a component with all colour codes removed. */
	public static String plain(Component component) {
		if (component == null) {
			return "";
		}
		String stripped = ChatFormatting.stripFormatting(component.getString());
		return stripped == null ? "" : stripped;
	}

	/** The SkyBlock item ID Hypixel stores in an item's custom data, or "" if it has none. */
	public static String skyblockId(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return "";
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null || data.isEmpty()) {
			return "";
		}
		return data.copyTag().getStringOr("id", "");
	}
}
