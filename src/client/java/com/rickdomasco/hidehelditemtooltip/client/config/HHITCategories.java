package com.rickdomasco.hidehelditemtooltip.client.config;

import java.util.EnumSet;
import java.util.Set;

/** Which {@link HideCategory categories} have their item names hidden. All are hidden by default. */
public final class HHITCategories {
	private final Set<HideCategory> hidden = EnumSet.allOf(HideCategory.class);

	public boolean isHidden(HideCategory category) {
		return hidden.contains(category);
	}

	public void setHidden(HideCategory category, boolean hide) {
		if (hide)
			hidden.add(category);
		else
			hidden.remove(category);
	}

	public void saveTo(HHITConfig config) {
		for (HideCategory category : HideCategory.values())
			config.setBoolean(category.configKey(), isHidden(category));
	}

	public static HHITCategories loadFrom(HHITConfig config) {
		HHITCategories categories = new HHITCategories();
		for (HideCategory category : HideCategory.values())
			categories.setHidden(category, config.getBoolean(category.configKey(), true));
		return categories;
	}
}
