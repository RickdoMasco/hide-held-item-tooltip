package com.rickdomasco.hidehelditemtooltip.client.config;

import java.util.Locale;

/** Groups of items whose name popup can be hidden or shown separately. */
public enum HideCategory {
	TOOLS,
	WEAPONS,
	ARMOR,
	BLOCKS,
	FOOD,
	OTHER;

	/** Lowercase name used in commands, e.g. {@code /hhit category tools off}. */
	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public String configKey() {
		return "hideCategory." + id();
	}

	public String translationKey() {
		return "hhitmod.category." + id();
	}
}
