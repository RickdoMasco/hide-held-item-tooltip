package com.rickdomasco.hidehelditemtooltip.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Creates the settings screen that fits the Minecraft version, and opens screens. */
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

	/** Shows a screen, or returns to the game for {@code null}. */
	public static void openScreen(Screen screen) {
		//? if >=26.2 {
		/*Minecraft.getInstance().gui.setScreen(screen);
		*///?} else {
		Minecraft.getInstance().setScreen(screen);
		//?}
	}
}
