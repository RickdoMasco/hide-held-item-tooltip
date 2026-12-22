package com.rickdomasco.hidehelditemtooltip.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.rickdomasco.hidehelditemtooltip.HHITMod;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
//? if >=1.19 {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
//?} else {
/*import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
*///?}
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class HHITModClient implements ClientModInitializer {
	//? if >=1.21.11 {
	private static final KeyMapping.Category HHIT_CATEGORY = KeyMapping.Category.register(HHITMod.id("hotkeys"));
	//?} else {
	/*private static final String HHIT_CATEGORY = "key.category.hhitmod.hotkeys";
	*///?}
	static final String SAVE_FAILED_KEY = "hhitmod.chat.save_failed";

	private static HHITConfig config;
	private static boolean hideHeldItemTooltip = true;
	private static boolean showRenamedItems;
	private static HHITBlacklist blacklist = new HHITBlacklist();
	private static HHITCategories categories = new HHITCategories();
	private static boolean settingsScreenRequested;
	private static final KeyMapping TOGGLE_KEY = new KeyMapping(
			"key.hhitmod.toggle",
			InputConstants.KEY_H,
			HHIT_CATEGORY);

	@Override
	public void onInitializeClient() {
		config = HHITConfig.createDefault();
		config.load();
		hideHeldItemTooltip = config.getBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, hideHeldItemTooltip);
		if (!config.contains(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY))
			setHideHeldItemTooltipEnabled(hideHeldItemTooltip);
		showRenamedItems = config.getBoolean(HHITConfig.SHOW_RENAMED_ITEMS_KEY, false);
		blacklist = HHITBlacklist.loadFrom(config);
		categories = HHITCategories.loadFrom(config);
		//? if >=1.19 {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> HHITCommands.register(dispatcher));
		//?} else {
		/*HHITCommands.register(ClientCommandManager.DISPATCHER);
		*///?}
		//? if >=26.1 {
		KeyMappingHelper.registerKeyMapping(TOGGLE_KEY);
		//?} else {
		/*KeyBindingHelper.registerKeyBinding(TOGGLE_KEY);
		*///?}
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (settingsScreenRequested) {
				settingsScreenRequested = false;
				openScreen(HHITCompat.createSettingsScreen(null));
			}

			if (!TOGGLE_KEY.consumeClick()) {
				return;
			}

			boolean saved = setHideHeldItemTooltipEnabled(!hideHeldItemTooltip);
			showToggleFeedback(hideHeldItemTooltip);
			if (!saved)
				showMessage(HHITText.translatable(SAVE_FAILED_KEY).withStyle(ChatFormatting.RED));
		});

		HHITMod.LOGGER.info("HHIT Mod client config loaded: hideHeldItemTooltip={}", hideHeldItemTooltip);
	}

	public static boolean isHideHeldItemTooltipEnabled() {
		return hideHeldItemTooltip;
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
		String customName = customName(stack);
		return HideRule.shouldHide(hideHeldItemTooltip,
				categories.isHidden(HHITItemCategories.of(stack)),
				blacklist.matches(itemId(stack), customName),
				customName != null,
				showRenamedItems);
	}

	public static List<HHITBlacklist.Entry> blacklistEntries() {
		return blacklist.entries();
	}

	public enum BlacklistChange { CHANGED, UNCHANGED, SAVE_FAILED }

	/** Adds an exception for the stack: by item type, or by item type and exact custom name if it has one. */
	/** Whether {@link #addToBlacklist(ItemStack)} would change nothing for this stack. */
	public static boolean isInBlacklist(ItemStack stack) {
		return blacklist.entries().contains(new HHITBlacklist.Entry(itemId(stack), customName(stack)));
	}

	public static BlacklistChange addToBlacklist(ItemStack stack) {
		return addToBlacklist(new HHITBlacklist.Entry(itemId(stack), customName(stack)));
	}

	public static BlacklistChange addToBlacklist(HHITBlacklist.Entry entry) {
		if (!blacklist.add(entry.itemId(), entry.customName()))
			return BlacklistChange.UNCHANGED;
		if (saveBlacklist())
			return BlacklistChange.CHANGED;
		blacklist.remove(entry.itemId(), entry.customName());
		return BlacklistChange.SAVE_FAILED;
	}

	public static BlacklistChange removeFromBlacklist(ItemStack stack) {
		return removeFromBlacklist(new HHITBlacklist.Entry(itemId(stack), customName(stack)));
	}

	public static BlacklistChange removeFromBlacklist(HHITBlacklist.Entry entry) {
		if (!blacklist.remove(entry.itemId(), entry.customName()))
			return BlacklistChange.UNCHANGED;
		if (saveBlacklist())
			return BlacklistChange.CHANGED;
		blacklist.add(entry.itemId(), entry.customName());
		return BlacklistChange.SAVE_FAILED;
	}

	private static boolean saveBlacklist() {
		blacklist.saveTo(config);
		return config.save();
	}

	public static String itemId(ItemStack stack) {
		return HHITCompat.itemId(stack.getItem());
	}

	public static String customName(ItemStack stack) {
		return HHITCompat.customName(stack);
	}

	/** Applies the setting and saves it. Returns {@code false} if the config file could not be written. */
	public static boolean setHideHeldItemTooltipEnabled(boolean enabled) {
		hideHeldItemTooltip = enabled;
		config.setBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, enabled);
		return config.save();
	}

	public static boolean isShowRenamedItemsEnabled() {
		return showRenamedItems;
	}

	/**
	 * Applies the "always show renamed items" option and saves it. Returns {@code false} if the config file
	 * could not be written.
	 */
	public static boolean setShowRenamedItemsEnabled(boolean enabled) {
		showRenamedItems = enabled;
		config.setBoolean(HHITConfig.SHOW_RENAMED_ITEMS_KEY, enabled);
		return config.save();
	}

	public static boolean isCategoryHidden(HideCategory category) {
		return categories.isHidden(category);
	}

	/** Applies the category setting and saves it. Returns {@code false} if the config file could not be written. */
	public static boolean setCategoryHidden(HideCategory category, boolean hide) {
		categories.setHidden(category, hide);
		categories.saveTo(config);
		return config.save();
	}

	public static void showToggleFeedback(boolean enabled) {
		showMessage(HHITText.translatable(enabled ? "hhitmod.chat.hidden" : "hhitmod.chat.visible")
				.withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
	}

	private static void showMessage(Component message) {
		HHITCompat.showChatMessage(message);
	}
}