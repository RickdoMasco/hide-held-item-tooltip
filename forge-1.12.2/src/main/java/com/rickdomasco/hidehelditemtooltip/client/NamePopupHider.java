package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITSettings;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * Hides the popup by ending its countdown. The game starts the countdown in a tick and draws the name only while it
 * runs, so ending it right before the HUD is drawn means the name never appears, not even for one frame.
 */
public final class NamePopupHider {
	private static final Field TICKS_LEFT = field("remainingHighlightTicks", "field_92017_k");
	private static final Field STACK = field("highlightingItemStack", "field_92016_l");

	private final HHITSettings settings;

	NamePopupHider(HHITSettings settings) {
		this.settings = settings;
	}

	/** @param names the name in the development environment and the one in the real game */
	private static Field field(String... names) {
		return ReflectionHelper.findField(GuiIngame.class, names);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
	public void beforeHud(RenderGameOverlayEvent.Pre event) {
		if (event.getType() != RenderGameOverlayEvent.ElementType.ALL)
			return;
		GuiIngame hud = Minecraft.getMinecraft().ingameGUI;
		try {
			if (TICKS_LEFT.getInt(hud) <= 0)
				return;
			// The stack the popup is about; for a moment after switching slots it is not the held one yet.
			ItemStack stack = (ItemStack) STACK.get(hud);
			if (!stack.isEmpty() && settings.shouldHide(HeldItems.describe(stack)))
				TICKS_LEFT.setInt(hud, 0);
		} catch (IllegalAccessException exception) {
			throw new IllegalStateException(exception);
		}
	}
}
