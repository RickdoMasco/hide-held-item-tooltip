package com.rickdomasco.hidehelditemtooltip.client;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/**
 * Sorts an item into a {@link HideCategory} using vanilla item tags and components. The server sends
 * the tags, so items from server-side mods may end up in {@link HideCategory#OTHER}.
 */
public final class HHITItemCategories {
	private HHITItemCategories() {
	}

	public static HideCategory of(ItemStack stack) {
		// Axes are both tools and weapons; checking tools first keeps them with the other tools.
		if (stack.is(ItemTags.MINING_ENCHANTABLE) || stack.is(ItemTags.FISHING_ENCHANTABLE))
			return HideCategory.TOOLS;
		if (stack.is(ItemTags.WEAPON_ENCHANTABLE) || stack.is(ItemTags.SWORDS) || stack.is(ItemTags.SPEARS)
				|| stack.is(ItemTags.MACE_ENCHANTABLE) || stack.is(ItemTags.TRIDENT_ENCHANTABLE)
				|| stack.is(ItemTags.BOW_ENCHANTABLE) || stack.is(ItemTags.CROSSBOW_ENCHANTABLE))
			return HideCategory.WEAPONS;
		if (stack.is(ItemTags.ARMOR_ENCHANTABLE))
			return HideCategory.ARMOR;
		// Food first: some foods, such as sweet berries, also place a block.
		if (stack.has(DataComponents.FOOD))
			return HideCategory.FOOD;
		if (stack.getItem() instanceof BlockItem)
			return HideCategory.BLOCKS;
		return HideCategory.OTHER;
	}
}
