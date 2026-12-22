package com.rickdomasco.hidehelditemtooltip;

import java.lang.reflect.Method;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

/**
 * Tinkers' Construct saves the automatic name of a tool, such as "Iron Pickaxe", in the same place as a name typed by
 * the player. Even the formatting code in front is the same, so the only way to tell them apart is to ask Tinkers'
 * what the automatic name would be.
 */
final class TinkersNames {
	private static final Method DEFAULT_NAME = findDefaultName();

	private TinkersNames() {
	}

	static boolean isAutomatic(ItemStack stack) {
		if (DEFAULT_NAME == null)
			return false;
		try {
			Object automatic = DEFAULT_NAME.invoke(null, stack);
			return automatic != null && plain((String) automatic).equals(plain(stack.getDisplayName()));
		} catch (ReflectiveOperationException exception) {
			// For example a tool made of a material that is no longer installed.
			return false;
		}
	}

	private static String plain(String name) {
		return EnumChatFormatting.getTextWithoutFormattingCodes(name);
	}

	/** Returns {@code null} without Tinkers' Construct. The method itself returns {@code null} for other items. */
	private static Method findDefaultName() {
		try {
			return Class.forName("tconstruct.library.crafting.ToolBuilder").getMethod("defaultToolName", ItemStack.class);
		} catch (ReflectiveOperationException | LinkageError exception) {
			return null;
		}
	}
}
