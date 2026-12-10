package com.rickdomasco.hidehelditemtooltip.client;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Items whose name popup stays visible while hiding is enabled.
 *
 * <p>An entry without a custom name matches every item of that type; an entry with a custom name
 * matches only items of that type renamed to exactly that name. Entries are stored in the config as
 * {@code blacklist.entry.<n>.itemId} and {@code blacklist.entry.<n>.customName}.
 */
public final class HHITBlacklist {
	private static final String PREFIX = "blacklist.entry.";
	private static final String ITEM_SUFFIX = ".itemId";
	private static final String NAME_SUFFIX = ".customName";

	private final Set<Entry> entries = new LinkedHashSet<>();

	public boolean add(String itemId, String customName) {
		return entries.add(new Entry(itemId, customName));
	}

	public boolean remove(String itemId, String customName) {
		return entries.remove(new Entry(itemId, customName));
	}

	public boolean matches(String itemId, String customName) {
		return entries.contains(new Entry(itemId, null))
				|| (customName != null && entries.contains(new Entry(itemId, customName)));
	}

	public List<Entry> entries() {
		return List.copyOf(entries);
	}

	public void saveTo(HHITConfig config) {
		config.removeKeysStartingWith(PREFIX);
		int index = 0;
		for (Entry entry : entries) {
			String prefix = PREFIX + index++;
			config.setString(prefix + ITEM_SUFFIX, entry.itemId());
			if (entry.customName() != null)
				config.setString(prefix + NAME_SUFFIX, entry.customName());
		}
	}

	public static HHITBlacklist loadFrom(HHITConfig config) {
		Map<Integer, Entry> byIndex = new TreeMap<>();
		for (String key : config.keys()) {
			if (!key.startsWith(PREFIX) || !key.endsWith(ITEM_SUFFIX))
				continue;

			int index;
			try {
				index = Integer.parseInt(key.substring(PREFIX.length(), key.length() - ITEM_SUFFIX.length()));
			} catch (NumberFormatException exception) {
				continue;
			}

			String itemId = config.getString(key);
			if (itemId == null || itemId.isBlank())
				continue;
			byIndex.put(index, new Entry(itemId.trim(), config.getString(PREFIX + index + NAME_SUFFIX)));
		}

		HHITBlacklist blacklist = new HHITBlacklist();
		byIndex.values().forEach(entry -> blacklist.add(entry.itemId(), entry.customName()));
		return blacklist;
	}

	public record Entry(String itemId, String customName) {
		public Entry {
			Objects.requireNonNull(itemId);
		}

		/** For chat messages, e.g. {@code minecraft:stick named "Builder's wand"}. */
		public String description() {
			return customName == null ? itemId : itemId + " named \"" + customName + "\"";
		}
	}
}
