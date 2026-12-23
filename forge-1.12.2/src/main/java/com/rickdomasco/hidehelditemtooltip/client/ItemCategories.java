package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.AimedItems;
import com.rickdomasco.hidehelditemtooltip.HideCategory;
import java.util.Set;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBed;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBlockSpecial;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemRedstone;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemSign;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

/** Sorts items into the same categories as the versions for newer Minecraft, using item classes and what Forge knows. */
final class ItemCategories {
	private static final String SWORD_CLASS = "sword";

	private ItemCategories() {
	}

	static HideCategory of(ItemStack stack) {
		Item item = stack.getItem();
		// Many modded tools and weapons extend none of the game's classes but do have Forge tool classes.
		Set<String> toolClasses = item.getToolClasses(stack);
		if (isTool(item, stack, toolClasses))
			return HideCategory.TOOLS;
		if (isWeapon(item, stack, toolClasses))
			return HideCategory.WEAPONS;
		if (isArmor(item, stack))
			return HideCategory.ARMOR;
		if (item instanceof ItemFood)
			return HideCategory.FOOD;
		return isBlock(item) ? HideCategory.BLOCKS : HideCategory.OTHER;
	}

	private static boolean isTool(Item item, ItemStack stack, Set<String> toolClasses) {
		if (item instanceof ItemTool || item instanceof ItemHoe || item instanceof ItemShears
				|| item instanceof ItemFishingRod)
			return true;
		if (item instanceof ItemSword)
			return false;
		return toolClasses.stream().anyMatch(name -> !name.equals(SWORD_CLASS))
				// Mining stone is enough, for example for the Atomic Disassembler of Mekanism.
				|| item.canHarvestBlock(Blocks.STONE.getDefaultState(), stack);
	}

	private static boolean isWeapon(Item item, ItemStack stack, Set<String> toolClasses) {
		return item instanceof ItemSword || item instanceof ItemBow || toolClasses.contains(SWORD_CLASS)
				|| item.getItemUseAction(stack) == EnumAction.BOW && AimedItems.isWeapon(item.getClass())
				|| item.getAttributeModifiers(EntityEquipmentSlot.MAINHAND, stack)
						.containsKey(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
	}

	private static boolean isArmor(Item item, ItemStack stack) {
		if (item instanceof ItemArmor)
			return true;
		EntityEquipmentSlot slot = item.getEquipmentSlot(stack);
		return slot != null && slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR;
	}

	/** Items that place a block. In this version many of them are not an {@link ItemBlock}. */
	private static boolean isBlock(Item item) {
		return item instanceof ItemBlock || item instanceof ItemBlockSpecial || item instanceof ItemDoor
				|| item instanceof ItemSign || item instanceof ItemBed || item instanceof ItemSkull
				|| item instanceof ItemRedstone || item instanceof ItemSeeds;
	}
}
