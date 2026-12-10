package com.rickdomasco.hidehelditemtooltip.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.rickdomasco.hidehelditemtooltip.HHITMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class HHITModClient implements ClientModInitializer {
	private static final KeyMapping.Category HHIT_CATEGORY = KeyMapping.Category.register(HHITMod.id("hotkeys"));
	static final String SAVE_FAILED_MESSAGE = "HHIT: could not save the setting, see the game log";

	private static HHITConfig config;
	private static boolean hideHeldItemTooltip = true;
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
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> HHITCommands.register(dispatcher));
		KeyMappingHelper.registerKeyMapping(TOGGLE_KEY);
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!TOGGLE_KEY.consumeClick()) {
				return;
			}

			boolean saved = setHideHeldItemTooltipEnabled(!hideHeldItemTooltip);
			showToggleFeedback(hideHeldItemTooltip);
			if (!saved)
				showMessage(Component.literal(SAVE_FAILED_MESSAGE).withStyle(ChatFormatting.RED));
		});

		HHITMod.LOGGER.info("HHIT Mod client config loaded: hideHeldItemTooltip={}", hideHeldItemTooltip);
	}

	public static boolean isHideHeldItemTooltipEnabled() {
		return hideHeldItemTooltip;
	}

	/** Applies the setting and saves it. Returns {@code false} if the config file could not be written. */
	public static boolean setHideHeldItemTooltipEnabled(boolean enabled) {
		hideHeldItemTooltip = enabled;
		config.setBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, enabled);
		return config.save();
	}

	public static void showToggleFeedback(boolean enabled) {
		showMessage(Component.literal(enabled ? "HHIT: tooltip hidden" : "HHIT: tooltip visible")
				.withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
	}

	private static void showMessage(Component message) {
		if (Minecraft.getInstance().player != null)
			Minecraft.getInstance().player.sendSystemMessage(message);
	}
}