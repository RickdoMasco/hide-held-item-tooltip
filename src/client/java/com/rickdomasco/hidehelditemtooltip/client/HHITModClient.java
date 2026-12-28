package com.rickdomasco.hidehelditemtooltip.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.rickdomasco.hidehelditemtooltip.HHITMod;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITCompat;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITText;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITBlacklist;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITSettings;
import com.rickdomasco.hidehelditemtooltip.client.screen.HHITScreens;
import java.nio.file.Path;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The state and logic of the mod. Each mod loader has its own class that starts it and calls {@link #tick()}. */
public final class HHITModClient {
	//? if >=1.21.11 {
	private static final KeyMapping.Category HHIT_CATEGORY = KeyMapping.Category.register(HHITMod.id("hotkeys"));
	//?} else {
	/*private static final String HHIT_CATEGORY = "key.category.hhitmod.hotkeys";
	*///?}
	private static HHITSettings settings;
	private static boolean settingsScreenRequested;
	private static final KeyMapping TOGGLE_KEY = new KeyMapping(
			"key.hhitmod.toggle",
			InputConstants.KEY_H,
			HHIT_CATEGORY);

	private HHITModClient() {
	}

	/** Loads the settings. Called once by the mod loader's own class. */
	public static void start(Path configDirectory) {
		settings = HHITSettings.load(configDirectory);
		HHITMod.LOGGER.info("HHIT Mod client config loaded: hideHeldItemTooltip={}", settings.isHidingEnabled());
	}

	/** Called by the mod loader's own class at the end of every client tick. */
	public static void tick() {
		if (settingsScreenRequested) {
			settingsScreenRequested = false;
			openScreen(HHITScreens.createSettingsScreen(null));
		}

		if (!TOGGLE_KEY.consumeClick())
			return;

		boolean hide = !settings.isHidingEnabled();
		boolean saved = settings.setHidingEnabled(hide);
		showToggleFeedback(hide);
		if (!saved)
			showMessage(HHITText.translatable(HHITSettings.SAVE_FAILED_KEY).withStyle(ChatFormatting.RED));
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

	public static KeyMapping toggleKey() {
		return TOGGLE_KEY;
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

	public static void showToggleFeedback(boolean enabled) {
		showMessage(HHITText.translatable(enabled ? "hhitmod.chat.hidden" : "hhitmod.chat.visible")
				.withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
	}

	private static void showMessage(Component message) {
		HHITCompat.showChatMessage(message);
	}
}
