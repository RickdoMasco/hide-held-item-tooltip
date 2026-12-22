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
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

final class MinecraftGame implements HHITGame {
	@Override
	public HeldItem heldItem() {
		ItemStack stack = HeldItems.stack();
		return stack.isEmpty() ? null : HeldItems.describe(stack);
	}

	@Override
	public boolean itemExists(String itemId) {
		Item item = item(itemId);
		return item != null && (ItemIds.variant(itemId) < 0 || HeldItems.hasVariants(item));
	}

	@Override
	public Collection<String> itemIds() {
		List<String> ids = new ArrayList<>();
		for (ResourceLocation id : ForgeRegistries.ITEMS.getKeys())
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
		Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new TextComponentString(text));
	}

	@Override
	public void openSettings() {
		HHITClient.openSettingsNextTick();
	}

	/** An example of the item, or an empty stack if it is not registered. */
	static ItemStack stack(String itemId) {
		Item item = item(itemId);
		return item == null ? ItemStack.EMPTY : new ItemStack(item, 1, Math.max(0, ItemIds.variant(itemId)));
	}

	static String name(String itemId) {
		ItemStack stack = stack(itemId);
		// An ID without a variant means every variant, so the name of one of them would be misleading.
		boolean everyVariant = ItemIds.variant(itemId) < 0 && HeldItems.hasVariants(stack.getItem());
		return stack.isEmpty() || everyVariant ? itemId : stack.getDisplayName();
	}

	private static Item item(String itemId) {
		ResourceLocation id = new ResourceLocation(ItemIds.withoutVariant(itemId));
		return ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : null;
	}
}
