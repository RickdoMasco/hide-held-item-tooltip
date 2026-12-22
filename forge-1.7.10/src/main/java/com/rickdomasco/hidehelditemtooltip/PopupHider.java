package com.rickdomasco.hidehelditemtooltip;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.item.ItemStack;

/**
 * Hides the popup without changing any game code. The HUD draws it only while {@link GuiIngame} remembers the item it
 * belongs to, so the item is taken away at the end of a tick and put back at the start of the next one. Frames are only
 * drawn in between, and the game's own countdown, which runs during the tick, never notices.
 */
public final class PopupHider {
	private static final Field HIGHLIGHTED_ITEM = ReflectionHelper.findField(GuiIngame.class, "highlightingItemStack",
			"field_92016_l");

	private ItemStack hidden;

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onClientTick(TickEvent.ClientTickEvent event) {
		GuiIngame hud = Minecraft.getMinecraft().ingameGUI;
		if (hud == null)
			return;
		try {
			if (event.phase == TickEvent.Phase.START)
				putBack(hud);
			else
				takeAway(hud);
		} catch (IllegalAccessException exception) {
			throw new IllegalStateException(exception);
		}
	}

	private void putBack(GuiIngame hud) throws IllegalAccessException {
		if (hidden != null && HIGHLIGHTED_ITEM.get(hud) == null)
			HIGHLIGHTED_ITEM.set(hud, hidden);
		hidden = null;
	}

	private void takeAway(GuiIngame hud) throws IllegalAccessException {
		ItemStack stack = (ItemStack) HIGHLIGHTED_ITEM.get(hud);
		if (stack != null && HHITClient.hidesName(stack)) {
			hidden = stack;
			HIGHLIGHTED_ITEM.set(hud, null);
		}
	}
}
