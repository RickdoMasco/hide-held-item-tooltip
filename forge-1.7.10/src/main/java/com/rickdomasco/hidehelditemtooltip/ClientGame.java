package com.rickdomasco.hidehelditemtooltip;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

final class ClientGame implements HHITGame {
	@Override
	public HeldItem heldItem() {
		return Items1710.describe(Items1710.heldStack());
	}

	@Override
	public boolean itemExists(String itemId) {
		return Items1710.stack(itemId) != null;
	}

	@Override
	public Collection<String> itemIds() {
		List<String> ids = new ArrayList<>();
		for (Object id : Item.itemRegistry.getKeys())
			ids.add(id.toString());
		return ids;
	}

	@Override
	public String itemName(String itemId) {
		ItemStack stack = Items1710.stack(itemId);
		return stack == null ? itemId : stack.getDisplayName();
	}

	@Override
	public String translate(String key, Object... arguments) {
		return I18n.format(key, arguments);
	}

	@Override
	public void showMessage(String text) {
		Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(toComponent(text));
	}

	/** Turns formatting codes into styles: the chat drops codes, but not styles, when it wraps a long line. */
	private static IChatComponent toComponent(String text) {
		IChatComponent message = new ChatComponentText("");
		EnumChatFormatting color = EnumChatFormatting.WHITE;
		for (String part : text.split("(?=\u00a7.)")) {
			EnumChatFormatting code = part.startsWith("\u00a7") ? byCode(part.charAt(1)) : null;
			if (code != null) {
				color = code;
				part = part.substring(2);
			}
			message.appendSibling(new ChatComponentText(part).setChatStyle(new ChatStyle().setColor(color)));
		}
		return message;
	}

	private static EnumChatFormatting byCode(char code) {
		for (EnumChatFormatting formatting : EnumChatFormatting.values()) {
			if (formatting.getFormattingCode() == code && formatting.isColor())
				return formatting;
		}
		return null;
	}

	@Override
	public void openSettings() {
		HHITClient.openSettingsSoon();
	}
}
