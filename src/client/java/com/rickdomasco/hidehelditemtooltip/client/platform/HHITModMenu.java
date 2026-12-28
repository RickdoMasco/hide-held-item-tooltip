package com.rickdomasco.hidehelditemtooltip.client.platform;

import com.rickdomasco.hidehelditemtooltip.client.screen.HHITScreens;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Opens the HHIT settings screen from Mod Menu's "Configure" button. Only loaded when Mod Menu is installed. */
public class HHITModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return HHITScreens::createSettingsScreen;
	}
}
