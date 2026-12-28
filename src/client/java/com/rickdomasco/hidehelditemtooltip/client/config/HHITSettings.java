package com.rickdomasco.hidehelditemtooltip.client.config;

import com.rickdomasco.hidehelditemtooltip.HHITMod;
import java.nio.file.Path;
import java.util.List;

/**
 * The player's settings: what they are now, and how to change them.
 *
 * <p>Every change is written to the settings file at once. Methods that change something say whether that worked,
 * so the caller can show an error. There are no game classes here, so all of this can be unit tested.
 */
public final class HHITSettings {
	/** The text to show when a change could not be saved. */
	public static final String SAVE_FAILED_KEY = "hhitmod.chat.save_failed";

	private final HHITConfig config;
	private final HHITBlacklist blacklist;
	private final HHITCategories categories;
	private boolean hidingEnabled;
	private boolean showRenamedItems;

	/** What happened to the blacklist: it changed, it already was like that, or the change could not be saved. */
	public enum Change { CHANGED, UNCHANGED, SAVE_FAILED }

	private HHITSettings(HHITConfig config) {
		this.config = config;
		hidingEnabled = config.getBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, true);
		showRenamedItems = config.getBoolean(HHITConfig.SHOW_RENAMED_ITEMS_KEY, false);
		blacklist = HHITBlacklist.loadFrom(config);
		categories = HHITCategories.loadFrom(config);
	}

	/** Reads {@code hhitmod.properties} in the given folder. Settings that are not in the file get their default. */
	public static HHITSettings load(Path configDirectory) {
		HHITConfig config = new HHITConfig(configDirectory.resolve(HHITMod.MOD_ID + ".properties"));
		boolean readable = config.load();
		HHITSettings settings = new HHITSettings(config);
		// Create the file on the first start, but never write over one that could not be read.
		if (readable && !config.contains(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY))
			settings.setHidingEnabled(settings.hidingEnabled);
		return settings;
	}

	/** The main switch. While it is off, every name is shown. */
	public boolean isHidingEnabled() {
		return hidingEnabled;
	}

	/** Applies the setting and saves it. Returns {@code false} if the file could not be written. */
	public boolean setHidingEnabled(boolean enabled) {
		hidingEnabled = enabled;
		config.setBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, enabled);
		return config.save();
	}

	/** Whether renamed items always show their name. */
	public boolean isShowRenamedItems() {
		return showRenamedItems;
	}

	/** Applies the setting and saves it. Returns {@code false} if the file could not be written. */
	public boolean setShowRenamedItems(boolean show) {
		showRenamedItems = show;
		config.setBoolean(HHITConfig.SHOW_RENAMED_ITEMS_KEY, show);
		return config.save();
	}

	public boolean isCategoryHidden(HideCategory category) {
		return categories.isHidden(category);
	}

	/** Applies the setting and saves it. Returns {@code false} if the file could not be written. */
	public boolean setCategoryHidden(HideCategory category, boolean hide) {
		categories.setHidden(category, hide);
		categories.saveTo(config);
		return config.save();
	}

	/**
	 * Whether the name of this item stays visible because of the blacklist. An entry without a custom name also
	 * covers renamed items of its type, so this is more than looking for the same entry in {@link #blacklist()}.
	 */
	public boolean isBlacklisted(String itemId, String customName) {
		return blacklist.matches(itemId, customName);
	}

	/** A copy of the blacklist entries, in the order they were added. */
	public List<HHITBlacklist.Entry> blacklist() {
		return blacklist.entries();
	}

	/** Adds the entry and saves. If saving fails, the entry is taken out again. */
	public Change addToBlacklist(HHITBlacklist.Entry entry) {
		if (!blacklist.add(entry.itemId(), entry.customName()))
			return Change.UNCHANGED;
		if (saveBlacklist())
			return Change.CHANGED;
		blacklist.remove(entry.itemId(), entry.customName());
		// Otherwise the next change of any setting would save the entry after all.
		blacklist.saveTo(config);
		return Change.SAVE_FAILED;
	}

	/** Removes the entry and saves. If saving fails, the entry is put back. */
	public Change removeFromBlacklist(HHITBlacklist.Entry entry) {
		if (!blacklist.remove(entry.itemId(), entry.customName()))
			return Change.UNCHANGED;
		if (saveBlacklist())
			return Change.CHANGED;
		blacklist.add(entry.itemId(), entry.customName());
		blacklist.saveTo(config);
		return Change.SAVE_FAILED;
	}

	private boolean saveBlacklist() {
		blacklist.saveTo(config);
		return config.save();
	}
}
