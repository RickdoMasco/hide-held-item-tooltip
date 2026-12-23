package com.rickdomasco.hidehelditemtooltip;

import java.nio.file.Path;
import java.util.List;

/** The player's settings. Every change is saved at once; setters return {@code false} if saving failed. */
public final class HHITSettings {
	public static final String MOD_ID = "hhitmod";

	private final HHITConfig config;
	private final HHITBlacklist blacklist;
	private final HHITCategories categories;
	private boolean hidingEnabled;
	private boolean showRenamedItems;

	public enum Change { CHANGED, UNCHANGED, SAVE_FAILED }

	private HHITSettings(HHITConfig config) {
		this.config = config;
		hidingEnabled = config.getBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, true);
		showRenamedItems = config.getBoolean(HHITConfig.SHOW_RENAMED_ITEMS_KEY, false);
		blacklist = HHITBlacklist.loadFrom(config);
		categories = HHITCategories.loadFrom(config);
	}

	public static HHITSettings load(Path configDirectory) {
		HHITConfig config = new HHITConfig(configDirectory.resolve(MOD_ID + ".properties"));
		boolean readable = config.load();
		HHITSettings settings = new HHITSettings(config);
		// Create the file on the first start, but never write over one that could not be read.
		if (readable && !config.contains(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY))
			settings.setHidingEnabled(true);
		return settings;
	}

	public boolean shouldHide(HeldItem item) {
		return HideRule.shouldHide(hidingEnabled, categories.isHidden(item.category()),
				blacklist.matches(item.itemId(), item.customName()), item.isRenamed(), showRenamedItems);
	}

	public boolean isHidingEnabled() {
		return hidingEnabled;
	}

	public boolean setHidingEnabled(boolean enabled) {
		hidingEnabled = enabled;
		config.setBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, enabled);
		return config.save();
	}

	public boolean isShowRenamedItems() {
		return showRenamedItems;
	}

	public boolean setShowRenamedItems(boolean show) {
		showRenamedItems = show;
		config.setBoolean(HHITConfig.SHOW_RENAMED_ITEMS_KEY, show);
		return config.save();
	}

	public boolean isCategoryHidden(HideCategory category) {
		return categories.isHidden(category);
	}

	public boolean setCategoryHidden(HideCategory category, boolean hide) {
		categories.setHidden(category, hide);
		categories.saveTo(config);
		return config.save();
	}

	public List<HHITBlacklist.Entry> blacklist() {
		return blacklist.entries();
	}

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
