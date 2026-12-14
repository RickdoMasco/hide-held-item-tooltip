package com.rickdomasco.hidehelditemtooltip.client;

/** Decides whether the name popup of the held item is hidden. Kept free of game classes so it can be unit tested. */
final class HideRule {
	private HideRule() {
	}

	/**
	 * @param hidingEnabled  the main toggle
	 * @param categoryHidden whether the item's category is set to hidden
	 * @param blacklisted    whether the item matches a blacklist entry
	 * @param renamed        whether the item has a custom name
	 * @param showRenamed    the "always show renamed items" option
	 */
	static boolean shouldHide(boolean hidingEnabled, boolean categoryHidden, boolean blacklisted, boolean renamed,
			boolean showRenamed) {
		return hidingEnabled && categoryHidden && !blacklisted && !(renamed && showRenamed);
	}
}
