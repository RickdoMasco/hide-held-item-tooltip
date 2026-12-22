package com.rickdomasco.hidehelditemtooltip;

import java.util.Objects;

/** The facts about a held stack that decide whether its name is hidden. */
public final class HeldItem {
	private final String itemId;
	private final String customName;
	private final HideCategory category;

	/**
	 * @param itemId     the registry ID, with the variant if the item has variants (see {@link ItemIds})
	 * @param customName the name given with an anvil, or {@code null}
	 */
	public HeldItem(String itemId, String customName, HideCategory category) {
		this.itemId = Objects.requireNonNull(itemId);
		this.customName = customName;
		this.category = Objects.requireNonNull(category);
	}

	public String itemId() {
		return itemId;
	}

	public String customName() {
		return customName;
	}

	public HideCategory category() {
		return category;
	}

	public HHITBlacklist.Entry toEntry() {
		return new HHITBlacklist.Entry(itemId, customName);
	}
}
