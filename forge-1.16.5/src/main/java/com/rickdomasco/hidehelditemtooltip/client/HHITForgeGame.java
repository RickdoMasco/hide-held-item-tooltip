package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITGame;
import com.rickdomasco.hidehelditemtooltip.HeldItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.registries.ForgeRegistries;

final class HHITForgeGame implements HHITGame {
	static HeldItem describe(ItemStack stack) {
		return new HeldItem(ForgeRegistries.ITEMS.getKey(stack.getItem()).toString(),
				stack.hasCustomHoverName() ? stack.getHoverName().getString() : null, ItemCategories.of(stack));
	}

	/** The item with this ID, or air if there is none. */
	static Item item(String itemId) {
		// Returns null for text that cannot be an ID, which may come from the command or an edited config file.
		ResourceLocation id = ResourceLocation.tryParse(itemId);
		return id != null && ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : Items.AIR;
	}

	/** The main hand item, or an empty stack outside a world. */
	static ItemStack heldStack() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.player == null ? ItemStack.EMPTY : minecraft.player.getMainHandItem();
	}

	@Override
	public HeldItem heldItem() {
		ItemStack stack = heldStack();
		return stack.isEmpty() ? null : describe(stack);
	}

	@Override
	public boolean itemExists(String itemId) {
		return item(itemId) != Items.AIR;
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
		Item item = item(itemId);
		return item == Items.AIR ? itemId : item.getName(new ItemStack(item)).getString();
	}

	@Override
	public String translate(String key, Object... arguments) {
		return I18n.get(key, arguments);
	}

	@Override
	public void showMessage(String text) {
		Minecraft.getInstance().gui.getChat().addMessage(new StringTextComponent(text));
	}

	@Override
	public void openSettings() {
		HHITClient.requestSettingsScreen();
	}
}
