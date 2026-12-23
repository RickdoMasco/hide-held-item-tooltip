package com.rickdomasco.hidehelditemtooltip;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBed;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemReed;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemSign;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraftforge.common.ISpecialArmor;

/**
 * Sorts an item into a {@link HideCategory}. Many big 1.7.10 mods do not extend the vanilla tool classes, so their own
 * classes and interfaces are recognised by name, without needing the mods.
 */
final class ItemCategories {
	private static final Set<String> TOOL_TYPES = new HashSet<>(Arrays.asList(
			"gregtech.api.items.MetaGeneratedTool",
			"gregtech.api.items.GT_MetaGenerated_Tool",
			"gregtech.api.items.ItemTool",
			"gregtech.common.items.ItemGTToolbox",
			"tconstruct.library.tools.HarvestTool",
			"tconstruct.items.tools.Chisel",
			"ic2.core.item.tool.ItemToolWrench",
			"ic2.core.item.tool.ItemToolHammer",
			"ic2.core.item.tool.ItemToolCutter",
			"codechicken.microblock.ItemSaw",
			"appeng.api.implementations.items.IAEWrench",
			"buildcraft.api.tools.IToolWrench",
			"cofh.api.item.IToolHammer",
			"crazypants.enderio.api.tool.ITool",
			"forestry.api.arboriculture.IToolGrafter",
			"forestry.api.core.IToolScoop",
			"mods.railcraft.api.core.items.IToolCrowbar",
			"mrtjp.projectred.api.IScrewdriver"));

	private static final Set<String> WEAPON_TYPES = new HashSet<>(Arrays.asList(
			"mods.battlegear2.api.weapons.IBattlegearWeapon",
			"tconstruct.items.tools.BowBase",
			"tconstruct.library.tools.Weapon",
			"tconstruct.library.weaponry.AmmoWeapon",
			"tconstruct.library.weaponry.ProjectileWeapon"));

	private static final ClassValue<Boolean> IS_TOOL_TYPE = new NamedTypes(TOOL_TYPES);
	private static final ClassValue<Boolean> IS_WEAPON_TYPE = new NamedTypes(WEAPON_TYPES);

	private ItemCategories() {
	}

	static HideCategory of(ItemStack stack) {
		// Axes are both tools and weapons; checking tools first keeps them with the other tools.
		if (isTool(stack))
			return HideCategory.TOOLS;
		if (isWeapon(stack))
			return HideCategory.WEAPONS;
		if (isArmor(stack))
			return HideCategory.ARMOR;
		if (isFood(stack))
			return HideCategory.FOOD;
		return isBlock(stack.getItem()) ? HideCategory.BLOCKS : HideCategory.OTHER;
	}

	private static boolean isTool(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof ItemTool || item instanceof ItemHoe || item instanceof ItemShears
				|| item instanceof ItemFishingRod || IS_TOOL_TYPE.get(item.getClass())
				|| !item.getToolClasses(stack).isEmpty()
				// Mining stone is enough, for example for the Atomic Disassembler of Mekanism.
				|| item.canHarvestBlock(Blocks.stone, stack);
	}

	private static boolean isWeapon(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof ItemSword || item instanceof ItemBow || IS_WEAPON_TYPE.get(item.getClass())
				|| stack.getItemUseAction() == EnumAction.bow && AimedItems.isWeapon(item.getClass())
				|| item.getAttributeModifiers(stack)
						.containsKey(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName());
	}

	private static boolean isArmor(ItemStack stack) {
		return stack.getItem() instanceof ItemArmor || stack.getItem() instanceof ISpecialArmor;
	}

	private static boolean isFood(ItemStack stack) {
		return stack.getItem() instanceof ItemFood || stack.getItemUseAction() == EnumAction.eat;
	}

	/** Doors, beds, signs and items such as cake or repeaters place a block but are not {@link ItemBlock}s. */
	private static boolean isBlock(Item item) {
		return item instanceof ItemBlock || item instanceof ItemDoor || item instanceof ItemBed
				|| item instanceof ItemSign || item instanceof ItemReed;
	}

	/** Whether a class, one of its superclasses or one of their interfaces has one of the names. Remembered per class. */
	private static final class NamedTypes extends ClassValue<Boolean> {
		private final Set<String> names;

		NamedTypes(Set<String> names) {
			this.names = names;
		}

		@Override
		protected Boolean computeValue(Class<?> type) {
			for (Class<?> current = type; current != null; current = current.getSuperclass()) {
				if (matches(current))
					return true;
			}
			return false;
		}

		private boolean matches(Class<?> type) {
			if (names.contains(type.getName()))
				return true;
			for (Class<?> parent : type.getInterfaces()) {
				if (matches(parent))
					return true;
			}
			return false;
		}
	}
}
