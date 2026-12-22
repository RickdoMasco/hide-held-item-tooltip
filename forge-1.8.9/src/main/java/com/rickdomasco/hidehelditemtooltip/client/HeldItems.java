package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HeldItem;
import com.rickdomasco.hidehelditemtooltip.ItemIds;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Describes item stacks for the shared code. */
final class HeldItems {
	private HeldItems() {
	}

	/** The held stack, or {@code null} if there is none or no world is open. */
	static ItemStack stack() {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		return player == null ? null : player.getHeldItem();
	}

	static HeldItem describe(ItemStack stack) {
		return new HeldItem(id(stack), stack.hasDisplayName() ? stack.getDisplayName() : null, ItemCategories.of(stack));
	}

	private static String id(ItemStack stack) {
		Item item = stack.getItem();
		String id = String.valueOf(Item.itemRegistry.getNameForObject(item));
		return hasVariants(item) ? ItemIds.withVariant(id, stack.getMetadata()) : id;
	}

	/** Whether the damage value tells different items apart. For items with durability it only counts the wear. */
	static boolean hasVariants(Item item) {
		return item.getHasSubtypes() && item.getMaxDamage() == 0;
	}
}
