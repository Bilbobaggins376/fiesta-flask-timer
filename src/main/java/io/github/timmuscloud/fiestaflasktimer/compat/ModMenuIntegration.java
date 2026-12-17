package io.github.timmuscloud.fiestaflasktimer.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.timmuscloud.fiestaflasktimer.screen.SettingsScreen;

/** Adds a settings button for this mod in Mod Menu. Mod Menu is optional: without it this class is never loaded. */
public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return SettingsScreen::new;
	}
}
