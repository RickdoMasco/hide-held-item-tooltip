package com.rickdomasco.hidehelditemtooltip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Items whose name popup stays visible while hiding is enabled.
 *
 * <p>An entry without a custom name matches every item of that type (see {@link ItemIds} for variants); an entry with a custom name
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
				|| entries.contains(new Entry(ItemIds.withoutVariant(itemId), null))
				|| (customName != null && entries.contains(new Entry(itemId, customName)));
	}

	public List<Entry> entries() {
		return Collections.unmodifiableList(new ArrayList<>(entries));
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
			if (itemId == null || itemId.trim().isEmpty())
				continue;
			byIndex.put(index, new Entry(itemId.trim(), config.getString(PREFIX + index + NAME_SUFFIX)));
		}

		HHITBlacklist blacklist = new HHITBlacklist();
		byIndex.values().forEach(entry -> blacklist.add(entry.itemId(), entry.customName()));
		return blacklist;
	}

	public static final class Entry {
		private final String itemId;
		private final String customName;

		public Entry(String itemId, String customName) {
			this.itemId = Objects.requireNonNull(itemId);
			this.customName = customName;
		}

		public String itemId() {
			return itemId;
		}

		/** The exact custom name to match, or {@code null} for every item of the type. */
		public String customName() {
			return customName;
		}

		@Override
		public boolean equals(Object other) {
			return other instanceof Entry && itemId.equals(((Entry) other).itemId)
					&& Objects.equals(customName, ((Entry) other).customName);
		}

		@Override
		public int hashCode() {
			return Objects.hash(itemId, customName);
		}
	}
}
