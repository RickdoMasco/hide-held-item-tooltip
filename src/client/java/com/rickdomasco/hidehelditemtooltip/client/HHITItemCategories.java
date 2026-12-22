package com.rickdomasco.hidehelditemtooltip.client;

//? if >=1.20.5
import net.minecraft.core.component.DataComponents;
//? if >=1.19.4
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
//? if <1.20.5 {
/*import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
*///?}

/**
 * Sorts an item into a {@link HideCategory} using vanilla item tags and components, or item classes before
 * Minecraft 1.20.5. The server sends the tags, so items from server-side mods may end up in
 * {@link HideCategory#OTHER}.
 */
public final class HHITItemCategories {
	private HHITItemCategories() {
	}

	public static HideCategory of(ItemStack stack) {
		// Axes are both tools and weapons; checking tools first keeps them with the other tools.
		if (isTool(stack))
			return HideCategory.TOOLS;
		if (isWeapon(stack))
			return HideCategory.WEAPONS;
		if (isArmor(stack))
			return HideCategory.ARMOR;
		// Food first: some foods, such as sweet berries, also place a block.
		if (isFood(stack))
			return HideCategory.FOOD;
		if (stack.getItem() instanceof BlockItem)
			return HideCategory.BLOCKS;
		return HideCategory.OTHER;
	}

	//? if >=1.20.5 {
	private static boolean isTool(ItemStack stack) {
		return stack.is(ItemTags.MINING_ENCHANTABLE) || stack.is(ItemTags.FISHING_ENCHANTABLE);
	}

	private static boolean isWeapon(ItemStack stack) {
		//? if >=1.21.11 {
		if (stack.is(ItemTags.SPEARS))
			return true;
		//?}
		return stack.is(ItemTags.WEAPON_ENCHANTABLE) || stack.is(ItemTags.SWORDS)
				|| stack.is(ItemTags.MACE_ENCHANTABLE) || stack.is(ItemTags.TRIDENT_ENCHANTABLE)
				|| stack.is(ItemTags.BOW_ENCHANTABLE) || stack.is(ItemTags.CROSSBOW_ENCHANTABLE);
	}

	private static boolean isArmor(ItemStack stack) {
		return stack.is(ItemTags.ARMOR_ENCHANTABLE);
	}

	private static boolean isFood(ItemStack stack) {
		return stack.has(DataComponents.FOOD);
	}
	//?} else {
	/*// Before 1.20.5 there are no tags for most groups, so the item classes decide; mods extend them too.
	private static boolean isTool(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof DiggerItem || item instanceof ShearsItem || item instanceof FishingRodItem
				|| hasToolTag(stack);
	}

	private static boolean isWeapon(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof SwordItem || item instanceof TridentItem || item instanceof ProjectileWeaponItem
				|| hasSwordTag(stack);
	}

	private static boolean isArmor(ItemStack stack) {
		return stack.getItem() instanceof ArmorItem;
	}

	private static boolean isFood(ItemStack stack) {
		return stack.isEdible();
	}
	*///?}

	//? if >=1.19.4 && <1.20.5 {
	/*private static boolean hasToolTag(ItemStack stack) {
		return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS)
				|| stack.is(ItemTags.HOES);
	}

	private static boolean hasSwordTag(ItemStack stack) {
		return stack.is(ItemTags.SWORDS);
	}
	*///?} else if <1.19.4 {
	/*private static boolean hasToolTag(ItemStack stack) {
		return false;
	}

	private static boolean hasSwordTag(ItemStack stack) {
		return false;
	}
	*///?}
}
