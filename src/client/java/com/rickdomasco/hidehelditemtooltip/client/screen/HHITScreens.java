package com.rickdomasco.hidehelditemtooltip.client.screen;

import net.minecraft.client.gui.screens.Screen;

/** Creates the settings screen that fits the Minecraft version. */
public final class HHITScreens {
	private HHITScreens() {
	}

	public static Screen createSettingsScreen(Screen parent) {
		//? if >=1.20 {
		return new HHITSettingsScreen(parent);
		//?} else {
		/*return new HHITOldSettingsScreen(parent);
		*///?}
	}
}
