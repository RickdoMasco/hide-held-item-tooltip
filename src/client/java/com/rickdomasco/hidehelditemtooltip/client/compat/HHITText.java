package com.rickdomasco.hidehelditemtooltip.client.compat;

import net.minecraft.network.chat.MutableComponent;
//? if >=1.19 {
import net.minecraft.network.chat.Component;
//?} else {
/*import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
*///?}

/** Creates chat components; the calls for it changed in Minecraft 1.19. */
public final class HHITText {
	private HHITText() {
	}

	public static MutableComponent translatable(String key, Object... args) {
		//? if >=1.19 {
		return Component.translatable(key, args);
		//?} else {
		/*return new TranslatableComponent(key, args);
		*///?}
	}

	public static MutableComponent literal(String text) {
		//? if >=1.19 {
		return Component.literal(text);
		//?} else {
		/*return new TextComponent(text);
		*///?}
	}
}
