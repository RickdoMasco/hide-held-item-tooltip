package com.rickdomasco.hidehelditemtooltip.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.DefaultedRegistry;
//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {
/*import net.minecraft.core.Registry;
*///?}
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
//? if >=1.20.5
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Item, registry, screen and chat calls that differ between Minecraft versions. */
final class HHITCompat {
	private HHITCompat() {
	}

	/** A method, not a constant, so the parts that need no registry also work in unit tests. */
	private static DefaultedRegistry<Item> items() {
		//? if >=1.19.3 {
		return BuiltInRegistries.ITEM;
		//?} else {
		/*return Registry.ITEM;
		*///?}
	}

	//? if >=1.21.11 {
	private static Identifier parseId(String id) {
		return Identifier.tryParse(id);
	}
	//?} else {
	/*private static ResourceLocation parseId(String id) {
		return ResourceLocation.tryParse(id);
	}
	*///?}

	static String itemId(Item item) {
		return items().getKey(item).toString();
	}

	/** The full form of an ID ({@code stone} becomes {@code minecraft:stone}), or {@code null} if it is not valid. */
	static String normalizeId(String id) {
		var parsed = parseId(id);
		return parsed == null ? null : parsed.toString();
	}

	/** The item with this ID, or {@link Items#AIR} if there is none. */
	static Item item(String id) {
		var parsed = parseId(id);
		if (parsed == null)
			return Items.AIR;
		//? if >=1.21.2 {
		return items().getValue(parsed);
		//?} else {
		/*return items().get(parsed);
		*///?}
	}

	static List<String> itemIds() {
		List<String> ids = new ArrayList<>();
		for (var id : items().keySet())
			ids.add(id.toString());
		return ids;
	}

	static Component itemName(Item item) {
		ItemStack stack = new ItemStack(item);
		//? if >=1.21.2 {
		return stack.getItemName();
		//?} else {
		/*return item.getName(stack);
		*///?}
	}

	/**
	 * Whether an {@link ItemStack} of this item can be created. Since 26.1 item components are bound only
	 * once a world is loaded, so this is false on the title screen.
	 */
	static boolean canCreateStack(Item item) {
		//? if >=26.1 {
		return item.builtInRegistryHolder().areComponentsBound();
		//?} else {
		/*return true;
		*///?}
	}

	/** The name given to the stack, for example with an anvil, or {@code null}. */
	static String customName(ItemStack stack) {
		//? if >=1.20.5 {
		Component name = stack.get(DataComponents.CUSTOM_NAME);
		return name == null ? null : name.getString();
		//?} else {
		/*return stack.hasCustomHoverName() ? stack.getHoverName().getString() : null;
		*///?}
	}

	static void setCustomName(ItemStack stack, String name) {
		//? if >=1.20.5 {
		stack.set(DataComponents.CUSTOM_NAME, HHITText.literal(name));
		//?} else {
		/*stack.setHoverName(HHITText.literal(name));
		*///?}
	}

	static Screen createSettingsScreen(Screen parent) {
		//? if >=1.20 {
		return new HHITSettingsScreen(parent);
		//?} else {
		/*return new HHITOldSettingsScreen(parent);
		*///?}
	}

	/** Shows a message in the player's own chat, if there is a player. */
	static void showChatMessage(Component message) {
		var player = Minecraft.getInstance().player;
		if (player == null)
			return;
		//? if >=26.1 {
		player.sendSystemMessage(message);
		//?} else {
		/*player.displayClientMessage(message, false);
		*///?}
	}
}
