package com.rickdomasco.hidehelditemtooltip;

import java.util.Objects;

/** The facts about a held stack that decide whether its name is hidden. */
public final class HeldItem {
	private final String itemId;
	private final String customName;
	private final boolean renamed;
	private final HideCategory category;

	/**
	 * @param itemId     the registry ID, with the variant if the item has variants (see {@link ItemIds})
	 * @param customName the name given with an anvil, or {@code null}
	 */
	public HeldItem(String itemId, String customName, HideCategory category) {
		this(itemId, customName, customName != null, category);
	}

	private HeldItem(String itemId, String customName, boolean renamed, HideCategory category) {
		this.itemId = Objects.requireNonNull(itemId);
		this.customName = customName;
		this.renamed = renamed;
		this.category = Objects.requireNonNull(category);
	}

	/**
	 * For an item that gets its own name from what it is made of. The blacklist tells these names apart like names given
	 * with an anvil, but the item does not count as renamed.
	 */
	public static HeldItem withAutomaticName(String itemId, String name, HideCategory category) {
		return new HeldItem(itemId, name, false, category);
	}

	public String itemId() {
		return itemId;
	}

	public String customName() {
		return customName;
	}

	/** Whether the player chose the name. */
	public boolean isRenamed() {
		return renamed;
	}

	public HideCategory category() {
		return category;
	}

	public HHITBlacklist.Entry toEntry() {
		return new HHITBlacklist.Entry(itemId, customName);
	}
}
