package com.rickdomasco.hidehelditemtooltip.client;

import com.mojang.blaze3d.platform.InputConstants;
//? if >=1.21.11
import com.rickdomasco.hidehelditemtooltip.HHITMod;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITCompat;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITText;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITSettings;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;

/** The key that turns hiding on and off, H unless the player picks another one in Controls. */
public final class HHITHotkey {
	private static KeyMapping key;

	private HHITHotkey() {
	}

	/** Creates the key. The mod loader's own class then registers it, so it shows up in Controls. */
	static void create() {
		//? if >=1.21.11 {
		KeyMapping.Category category = KeyMapping.Category.register(HHITMod.id("hotkeys"));
		//?} else {
		/*String category = "key.category.hhitmod.hotkeys";
		*///?}
		key = new KeyMapping("key.hhitmod.toggle", InputConstants.KEY_H, category);
	}

	public static KeyMapping key() {
		return key;
	}

	/** Called every client tick: if the key was pressed, switches hiding and tells the player in chat. */
	static void tick(HHITSettings settings) {
		if (!key.consumeClick())
			return;
		boolean hide = !settings.isHidingEnabled();
		boolean saved = settings.setHidingEnabled(hide);
		HHITCompat.showChatMessage(HHITText.translatable(hide ? "hhitmod.chat.hidden" : "hhitmod.chat.visible")
				.withStyle(hide ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
		if (!saved)
			HHITCompat.showChatMessage(HHITText.translatable(HHITSettings.SAVE_FAILED_KEY).withStyle(ChatFormatting.RED));
	}
}
