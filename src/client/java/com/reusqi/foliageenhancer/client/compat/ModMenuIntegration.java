package com.reusqi.foliageenhancer.client.compat;

import com.reusqi.foliageenhancer.client.gui.FoliageSettingsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Optional Mod Menu entrypoint: adds a "Configure" button for Foliage Enhancer
 * in Mod Menu's list, as a fallback in case another mod hides or replaces our
 * button on the Options screen. Only loaded by Mod Menu itself, so the mod runs
 * fine without Mod Menu installed.
 */
public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return FoliageSettingsScreen::new;
	}
}
