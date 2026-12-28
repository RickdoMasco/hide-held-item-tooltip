package com.rickdomasco.hidehelditemtooltip.client.platform;

import com.rickdomasco.hidehelditemtooltip.client.command.HHITFeedback;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Answers {@code /hhit} in the player's own chat, for mod loaders whose command source has no client player. */
final class HHITChatFeedback implements HHITFeedback {
	@Override
	public void sendFeedback(Component message) {
		HHITCompat.showChatMessage(message);
	}

	@Override
	public void sendError(Component message) {
		HHITCompat.showChatMessage(message.copy().withStyle(ChatFormatting.RED));
	}

	@Override
	public ItemStack heldItem() {
		return Minecraft.getInstance().player.getMainHandItem();
	}
}
