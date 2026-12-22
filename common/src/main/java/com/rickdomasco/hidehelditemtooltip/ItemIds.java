package com.rickdomasco.hidehelditemtooltip;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Item IDs as text. Before Minecraft 1.13 many different items share one ID and differ only by a number (damage
 * value), so an ID can end with it: {@code minecraft:dye:4} is lapis lazuli, {@code minecraft:dye} is every dye.
 */
public final class ItemIds {
	private static final Pattern VARIANT = Pattern.compile("(.+:.+):(\\d+)");
	private static final Pattern SHORT_VARIANT = Pattern.compile("([^:]+):(\\d+)");

	private ItemIds() {
	}

	public static String withVariant(String id, int variant) {
		return id + ":" + variant;
	}

	/** {@code minecraft:dye:4} becomes {@code minecraft:dye}; an ID without a variant stays as it is. */
	public static String withoutVariant(String id) {
		Matcher matcher = VARIANT.matcher(id);
		return matcher.matches() ? matcher.group(1) : id;
	}

	/** The number at the end of the ID, or -1 if there is none. */
	public static int variant(String id) {
		Matcher matcher = VARIANT.matcher(id);
		if (!matcher.matches())
			return -1;
		try {
			return Integer.parseInt(matcher.group(2));
		} catch (NumberFormatException exception) {
			return -1;
		}
	}

	/**
	 * The full form of what a player typed ({@code dye:4} becomes {@code minecraft:dye:4}), or {@code null} if it
	 * is empty. Upper case is kept, because old mods use it in their IDs.
	 */
	public static String normalize(String input) {
		String id = input == null ? "" : input.trim();
		if (id.isEmpty() || id.startsWith(":") || id.endsWith(":"))
			return null;
		if (id.indexOf(':') < 0 || SHORT_VARIANT.matcher(id).matches())
			return "minecraft:" + id.toLowerCase(Locale.ROOT);
		return id;
	}
}
