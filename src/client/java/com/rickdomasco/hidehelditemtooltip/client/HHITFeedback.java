package com.rickdomasco.hidehelditemtooltip.client;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** What the {@code /hhit} command needs from the player who runs it. */
public interface HHITFeedback {
	void sendFeedback(Component message);

	void sendError(Component message);

	/** The stack in the player's main hand. */
	ItemStack heldItem();
}
