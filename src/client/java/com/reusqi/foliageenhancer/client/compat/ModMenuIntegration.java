package com.reusqi.foliageenhancer.client.compat;

import com.reusqi.foliageenhancer.client.gui.FoliageSettingsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return FoliageSettingsScreen::new;
	}
}
