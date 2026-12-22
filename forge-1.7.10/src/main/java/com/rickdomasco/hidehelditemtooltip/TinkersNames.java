package com.rickdomasco.hidehelditemtooltip;

import cpw.mods.fml.relauncher.ReflectionHelper;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringTranslate;

/**
 * Recognises the automatic names of Tinkers' Construct tools, such as "Iron Pickaxe". Many versions save them in the
 * same place as a name typed by the player, with the same formatting code in front, so the only way to tell them apart
 * is to work out what the automatic name would be.
 */
final class TinkersNames {
	private static final Tinkers TINKERS = Tinkers.find();
	private static Map<String, String> english;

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
			// Servers save the English name, whatever language the player uses.
			return name.equals(plain(automatic)) || name.equals(englishName(stack));
		} catch (ReflectiveOperationException | RuntimeException exception) {
			// For example a tool made of a material that is no longer installed.
			return false;
		}
	}

	/** The same steps as Tinkers' own method. Finds no match for a material that another mod adds. */
	private static String englishName(ItemStack stack) throws ReflectiveOperationException {
		Object material = TINKERS.material.invoke(null, stack.getTagCompound().getCompoundTag("InfiTool").getInteger("Head"));
		String tool = "tool." + ((String) TINKERS.toolName.invoke(stack.getItem())).toLowerCase();
		String materialName = (String) ReflectionHelper.findField(material.getClass(), "materialName").get(material);
		String materialKey = (String) ReflectionHelper.findField(material.getClass(), "localizationString").get(material);

		Map<String, String> texts = english();
		String special = texts.get(tool + "." + materialName.toLowerCase().replaceAll("[ _]", ""));
		if (special != null)
			return special;
		String prefix = texts.getOrDefault(materialKey + ".display", texts.get(materialKey));
		return prefix + " " + texts.get(tool);
	}

	private static Map<String, String> english() {
		if (english == null) {
			try (InputStream file = Minecraft.getMinecraft().getResourceManager()
					.getResource(new ResourceLocation("tinker", "lang/en_US.lang")).getInputStream()) {
				english = StringTranslate.parseLangFile(file);
			} catch (IOException exception) {
				english = Collections.emptyMap();
			}
		}
		return english;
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
