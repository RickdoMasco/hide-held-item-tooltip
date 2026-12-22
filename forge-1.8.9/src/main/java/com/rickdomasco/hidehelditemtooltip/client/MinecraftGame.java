package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITGame;
import com.rickdomasco.hidehelditemtooltip.HeldItem;
import com.rickdomasco.hidehelditemtooltip.ItemIds;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ResourceLocation;

final class MinecraftGame implements HHITGame {
	@Override
	public HeldItem heldItem() {
		ItemStack stack = HeldItems.stack();
		return stack == null ? null : HeldItems.describe(stack);
	}

	@Override
	public boolean itemExists(String itemId) {
		Item item = item(itemId);
		return item != null && (ItemIds.variant(itemId) < 0 || HeldItems.hasVariants(item));
	}

	@Override
	public Collection<String> itemIds() {
		List<String> ids = new ArrayList<>();
		for (ResourceLocation id : Item.itemRegistry.getKeys())
			ids.add(id.toString());
		return ids;
	}

	@Override
	public String itemName(String itemId) {
		return name(itemId);
	}

	@Override
	public String translate(String key, Object... arguments) {
		return I18n.format(key, arguments);
	}

	@Override
	public void showMessage(String text) {
		Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(text));
	}

	@Override
	public void openSettings() {
		HHITClient.openSettingsNextTick();
	}

	/** An example of the item, or {@code null} if it is not registered. */
	static ItemStack stack(String itemId) {
		Item item = item(itemId);
		return item == null ? null : new ItemStack(item, 1, Math.max(0, ItemIds.variant(itemId)));
	}

	static String name(String itemId) {
		ItemStack stack = stack(itemId);
		if (stack == null)
			return itemId;
		// An ID without a variant means every variant, so the name of one of them would be misleading.
		boolean everyVariant = ItemIds.variant(itemId) < 0 && HeldItems.hasVariants(stack.getItem());
		return everyVariant ? itemId : stack.getDisplayName();
	}

	private static Item item(String itemId) {
		String name = ItemIds.withoutVariant(itemId);
		ResourceLocation id = new ResourceLocation(name);
		// IDs may contain upper case here, and settings match them exactly, so another spelling is a different ID.
		return id.toString().equals(name) && Item.itemRegistry.containsKey(id) ? Item.itemRegistry.getObject(id) : null;
	}
}
