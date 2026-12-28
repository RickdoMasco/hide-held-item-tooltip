package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITMod;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITCompat;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITBlacklist;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITSettings;
import com.rickdomasco.hidehelditemtooltip.client.screen.HHITScreens;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/** The state and logic of the mod. Each mod loader has its own class that starts it and calls {@link #tick()}. */
public final class HHITModClient {
	private static HHITSettings settings;
	private static boolean settingsScreenRequested;

	private HHITModClient() {
	}

	/** Loads the settings and creates the hotkey. Called once by the mod loader's own class. */
	public static void start(Path configDirectory) {
		// First, because the mod loader registers the key right after this method.
		HHITHotkey.create();
		settings = HHITSettings.load(configDirectory);
		HHITMod.LOGGER.info("HHIT Mod client config loaded: hideHeldItemTooltip={}", settings.isHidingEnabled());
	}

	/** Called by the mod loader's own class at the end of every client tick. */
	public static void tick() {
		if (settingsScreenRequested) {
			settingsScreenRequested = false;
			openScreen(HHITScreens.createSettingsScreen(null));
		}

		HHITHotkey.tick(settings);
	}

	/** The player's settings. Available once {@link #start} has run. */
	public static HHITSettings settings() {
		return settings;
	}

	/**
	 * Opens the settings screen on the next client tick. Opening it straight from a chat command does not
	 * work: the chat screen closes itself right after the command runs, taking the new screen with it.
	 */
	public static void requestSettingsScreen() {
		settingsScreenRequested = true;
	}

	/** Shows a screen, or returns to the game for {@code null}. */
	public static void openScreen(Screen screen) {
		//? if >=26.2 {
		/*Minecraft.getInstance().gui.setScreen(screen);
		*///?} else {
		Minecraft.getInstance().setScreen(screen);
		//?}
	}

	/** Whether the name popup should be hidden for the given held item. */
	public static boolean shouldHideHeldItemTooltip(ItemStack stack) {
		// Asked every frame while the name is on screen, so skip the work when nothing is hidden.
		if (settings == null || !settings.isHidingEnabled())
			return false;
		HHITBlacklist.Entry item = entryOf(stack);
		boolean renamed = item.customName() != null;
		return HideRule.shouldHide(settings.isHidingEnabled(),
				settings.isCategoryHidden(HHITItemCategories.of(stack)),
				settings.isBlacklisted(item.itemId(), item.customName()),
				renamed,
				settings.isShowRenamedItems());
	}

	/** The blacklist entry for this stack: its item type, plus its custom name if it has one. */
	public static HHITBlacklist.Entry entryOf(ItemStack stack) {
		return new HHITBlacklist.Entry(HHITCompat.itemId(stack.getItem()), HHITCompat.customName(stack));
	}
}
