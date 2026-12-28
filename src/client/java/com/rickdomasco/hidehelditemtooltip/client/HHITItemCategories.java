package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.client.config.HideCategory;
//? if >=1.20.5
import net.minecraft.core.component.DataComponents;
//? if >=1.20.5
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
//? if <1.20.5 {
/*import com.rickdomasco.hidehelditemtooltip.client.compat.HHITCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
*///?}
//? if >=1.19.3 && <1.20.5 {
/*import net.minecraft.core.registries.Registries;
*///?} else if <1.19.3 {
/*import net.minecraft.core.Registry;
*///?}

/**
 * Sorts an item into a {@link HideCategory} using vanilla item tags and components, or before Minecraft 1.20.5
 * item classes, the common tags of mods and what the item can do. The server sends the tags, so items from
 * server-side mods may end up in {@link HideCategory#OTHER}.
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
	/*// Before 1.20.5 vanilla has no tags for most groups, so the item classes decide. Mods that write their own
	// classes are recognised by the tags mods share, or by what the item can do.
	private static final List<TagKey<Item>> TOOL_TAGS = commonTags("axes", "fishing_rods", "hoes", "pickaxes",
			"shears", "shovels", "wrench", "wrenches");
	private static final List<TagKey<Item>> WEAPON_TAGS = commonTags("bows", "crossbows", "spears", "swords",
			"tridents");
	private static final List<TagKey<Item>> ARMOR_TAGS = commonTags("armors", "boots", "chestplates", "helmets",
			"leggings");
	/^* Guns that no tag, class or attribute gives away. ^/
	private static final Set<String> GUNS = Set.of("botania:slingshot", "immersiveengineering:chemthrower",
			"immersiveengineering:railgun", "immersiveengineering:revolver", "tacz:modern_kinetic_gun");

	private static boolean isTool(ItemStack stack) {
		Item item = stack.getItem();
		if (item instanceof DiggerItem || item instanceof ShearsItem || item instanceof FishingRodItem)
			return true;
		if (item instanceof SwordItem)
			return false;
		return hasTag(stack, TOOL_TAGS) || canDig(stack, Blocks.STONE) || canDig(stack, Blocks.OAK_LOG)
				|| canDig(stack, Blocks.DIRT);
	}

	/^* Whether this item digs the block faster than a hand, or gets drops from it that a hand does not. ^/
	private static boolean canDig(ItemStack stack, Block block) {
		BlockState state = block.defaultBlockState();
		// A hand has speed 1. Tools that run on energy may be as slow when empty, but still get the drops.
		return stack.getDestroySpeed(state) > 1
				|| state.requiresCorrectToolForDrops() && stack.isCorrectToolForDrops(state);
	}

	private static boolean isWeapon(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof SwordItem || item instanceof TridentItem || item instanceof ProjectileWeaponItem
				|| hasTag(stack, WEAPON_TAGS) || GUNS.contains(HHITCompat.itemId(item))
				// Most modded weapons at least add attack damage.
				|| stack.getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE);
	}

	private static boolean isArmor(ItemStack stack) {
		if (stack.getItem() instanceof ArmorItem || hasTag(stack, ARMOR_TAGS))
			return true;
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (slot.getType() == EquipmentSlot.Type.ARMOR
					&& stack.getAttributeModifiers(slot).containsKey(Attributes.ARMOR))
				return true;
		}
		return false;
	}

	private static boolean isFood(ItemStack stack) {
		return stack.isEdible();
	}

	private static boolean hasTag(ItemStack stack, List<TagKey<Item>> tags) {
		for (TagKey<Item> tag : tags) {
			if (stack.is(tag))
				return true;
		}
		return false;
	}

	/^* The names Fabric, Forge and vanilla use for the same group. A tag that nobody fills in is simply empty. ^/
	private static List<TagKey<Item>> commonTags(String... names) {
		List<TagKey<Item>> tags = new ArrayList<>();
		for (String name : names) {
			for (String prefix : new String[] {"minecraft:", "c:", "fabric:", "forge:", "forge:tools/"})
				tags.add(itemTag(new ResourceLocation(prefix + name)));
		}
		return tags;
	}
	*///?}

	//? if >=1.19.3 && <1.20.5 {
	/*private static TagKey<Item> itemTag(ResourceLocation id) {
		return TagKey.create(Registries.ITEM, id);
	}
	*///?} else if <1.19.3 {
	/*private static TagKey<Item> itemTag(ResourceLocation id) {
		return TagKey.create(Registry.ITEM_REGISTRY, id);
	}
	*///?}
}
