package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.AimedItems;
import com.rickdomasco.hidehelditemtooltip.HideCategory;
import java.util.Set;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.ShootableItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.item.TridentItem;
import net.minecraft.item.UseAction;
import net.minecraft.tags.ITag;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ToolType;

/**
 * Sorts an item into a {@link HideCategory} by its class. Mods with their own tool classes are recognised by
 * Forge's tool types, or by {@code forge:tools/...} tags if some mod adds them.
 */
final class ItemCategories {
	/** Not one of Forge's own types, but a mod may define it, and then it means a weapon and not a tool. */
	private static final ToolType SWORD_TYPE = ToolType.get("sword");
	private static final ResourceLocation[] TOOL_TAGS = tags("shears", "tools/axes", "tools/fishing_rods", "tools/hoes",
			"tools/pickaxes", "tools/shears", "tools/shovels");
	private static final ResourceLocation[] WEAPON_TAGS = tags("swords", "tools/bows", "tools/crossbows",
			"tools/swords", "tools/tridents");

	private ItemCategories() {
	}

	static HideCategory of(ItemStack stack) {
		Item item = stack.getItem();
		// Axes are both tools and weapons; checking tools first keeps them with the other tools.
		if (isTool(stack, item))
			return HideCategory.TOOLS;
		if (isWeapon(stack, item))
			return HideCategory.WEAPONS;
		if (item instanceof ArmorItem)
			return HideCategory.ARMOR;
		// Food first: some foods, such as sweet berries, also place a block.
		if (stack.isEdible())
			return HideCategory.FOOD;
		if (item instanceof BlockItem)
			return HideCategory.BLOCKS;
		return HideCategory.OTHER;
	}

	private static boolean isTool(ItemStack stack, Item item) {
		if (item instanceof ToolItem || item instanceof ShearsItem || item instanceof FishingRodItem)
			return true;
		if (item instanceof SwordItem)
			return false;
		Set<ToolType> types = stack.getToolTypes();
		return !types.isEmpty() && !types.contains(SWORD_TYPE) || hasTag(item, TOOL_TAGS)
				// Mining stone is enough, for example for the Atomic Disassembler of Mekanism.
				|| stack.isCorrectToolForDrops(Blocks.STONE.defaultBlockState());
	}

	private static boolean isWeapon(ItemStack stack, Item item) {
		return item instanceof SwordItem || item instanceof TridentItem || item instanceof ShootableItem
				|| stack.getToolTypes().contains(SWORD_TYPE) || hasTag(item, WEAPON_TAGS)
				// Modded guns are often aimed like a bow, and other modded weapons at least add attack damage.
				|| stack.getUseAnimation() == UseAction.BOW && AimedItems.isWeapon(item.getClass())
				|| stack.getAttributeModifiers(EquipmentSlotType.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE);
	}

	/** Looks the tags up by name, because most of them exist only if some mod adds them. */
	private static boolean hasTag(Item item, ResourceLocation[] ids) {
		for (ResourceLocation id : ids) {
			ITag<Item> tag = ItemTags.getAllTags().getTag(id);
			if (tag != null && tag.contains(item))
				return true;
		}
		return false;
	}

	private static ResourceLocation[] tags(String... paths) {
		ResourceLocation[] ids = new ResourceLocation[paths.length];
		for (int i = 0; i < paths.length; i++)
			ids[i] = new ResourceLocation("forge", paths[i]);
		return ids;
	}
}
