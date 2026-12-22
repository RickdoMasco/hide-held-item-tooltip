package com.rickdomasco.hidehelditemtooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Converts between the game's item stacks and the IDs in the settings. */
final class Items1710 {
	private Items1710() {
	}

	/** The stack in the player's hand, or {@code null}. */
	static ItemStack heldStack() {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		return player == null ? null : player.getCurrentEquippedItem();
	}

	/** Returns {@code null} for no stack and for an item that is not registered. */
	static HeldItem describe(ItemStack stack) {
		if (stack == null || stack.getItem() == null)
			return null;
		String id = Item.itemRegistry.getNameForObject(stack.getItem());
		if (id == null)
			return null;
		if (hasVariants(stack.getItem()))
			id = ItemIds.withVariant(id, stack.getItemDamage());
		HideCategory category = ItemCategories.of(stack);
		if (TinkersNames.isAutomatic(stack))
			return HeldItem.withAutomaticName(id, stack.getDisplayName(), category);
		return new HeldItem(id, stack.hasDisplayName() ? stack.getDisplayName() : null, category);
	}

	/** The item with this ID, or {@code null} if there is none. */
	static ItemStack stack(String itemId) {
		Item item = (Item) Item.itemRegistry.getObject(ItemIds.withoutVariant(itemId));
		int variant = ItemIds.variant(itemId);
		if (item == null || (variant >= 0 && !hasVariants(item)))
			return null;
		return new ItemStack(item, 1, Math.max(variant, 0));
	}

	/** For items that wear out, the damage value is their wear and not a variant. */
	private static boolean hasVariants(Item item) {
		return item.getHasSubtypes() && item.getMaxDamage() == 0;
	}
}
