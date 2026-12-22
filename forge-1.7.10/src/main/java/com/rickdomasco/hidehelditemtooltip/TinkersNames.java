package com.rickdomasco.hidehelditemtooltip;

import cpw.mods.fml.common.registry.LanguageRegistry;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.Language;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

/**
 * Recognises the automatic names of Tinkers' Construct tools, such as "Iron Pickaxe". Many versions save them in the
 * same place as a name typed by the player, with the same formatting code in front, so the only way to tell them apart
 * is to work out what the automatic name would be.
 */
final class TinkersNames {
	private static final Tinkers TINKERS = Tinkers.find();
	private static final Map<String, Set<String>> NAMES = new HashMap<>();

	private TinkersNames() {
	}

	static boolean isAutomatic(ItemStack stack) {
		if (TINKERS == null)
			return false;
		try {
			// Null for everything that is not a Tinkers' tool.
			String automatic = (String) TINKERS.defaultName.invoke(null, stack);
			if (automatic == null)
				return false;
			// Newer versions for GT New Horizons do not save the automatic name.
			if (!stack.hasDisplayName())
				return true;
			String name = plain(stack.getDisplayName());
			return name.equals(plain(automatic)) || namesInAllLanguages(stack).contains(name);
		} catch (ReflectiveOperationException | RuntimeException exception) {
			// For example a tool made of a material that is no longer installed.
			return false;
		}
	}

	/**
	 * The automatic name in every language. The name is saved in the language of whoever made the tool: English on a
	 * server, and any language in a world that was played in another one before.
	 */
	private static Set<String> namesInAllLanguages(ItemStack stack) throws ReflectiveOperationException {
		Object material = TINKERS.material.invoke(null, stack.getTagCompound().getCompoundTag("InfiTool").getInteger("Head"));
		String tool = "tool." + ((String) TINKERS.toolName.invoke(stack.getItem())).toLowerCase();
		String materialName = (String) ReflectionHelper.findField(material.getClass(), "materialName").get(material);
		String materialKey = (String) ReflectionHelper.findField(material.getClass(), "localizationString").get(material);
		String special = tool + "." + materialName.toLowerCase().replaceAll("[ _]", "");

		Set<String> names = NAMES.get(special);
		if (names == null) {
			names = new HashSet<>();
			for (Object language : Minecraft.getMinecraft().getLanguageManager().getLanguages())
				names.add(plain(nameIn(((Language) language).getLanguageCode(), special, materialKey, tool)));
			NAMES.put(special, names);
		}
		return names;
	}

	/** The same steps as Tinkers' own method. */
	private static String nameIn(String language, String special, String materialKey, String tool) {
		String specialName = text(language, special);
		if (specialName != null)
			return specialName;
		String prefix = text(language, materialKey + ".display");
		if (prefix == null)
			prefix = textOrKey(language, materialKey);
		// Only the versions for GT New Horizons have a format.
		String format = text(language, "tool.nameformat");
		return String.format(format == null ? "%s %s" : format, prefix, textOrKey(language, tool));
	}

	/** Forge keeps the texts of all mods in all languages. Like the game, this uses English for missing texts. */
	private static String text(String language, String key) {
		String text = LanguageRegistry.instance().getStringLocalization(key, language);
		if (text.isEmpty())
			text = LanguageRegistry.instance().getStringLocalization(key, "en_US");
		return text.isEmpty() ? null : text;
	}

	private static String textOrKey(String language, String key) {
		String text = text(language, key);
		return text == null ? key : text;
	}

	private static String plain(String name) {
		return EnumChatFormatting.getTextWithoutFormattingCodes(name);
	}

	/** The parts of Tinkers' that are needed, looked up by name because the mod is optional. */
	private static final class Tinkers {
		final Method defaultName;
		final Method material;
		final Method toolName;

		private Tinkers() throws ReflectiveOperationException {
			defaultName = Class.forName("tconstruct.library.crafting.ToolBuilder").getMethod("defaultToolName", ItemStack.class);
			material = Class.forName("tconstruct.library.TConstructRegistry").getMethod("getMaterial", int.class);
			toolName = Class.forName("tconstruct.library.tools.ToolCore").getMethod("getToolName");
		}

		static Tinkers find() {
			try {
				return new Tinkers();
			} catch (ReflectiveOperationException | LinkageError exception) {
				return null;
			}
		}
	}
}
