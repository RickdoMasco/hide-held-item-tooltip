package com.rickdomasco.hidehelditemtooltip;

import java.util.Collection;

/** What the shared code needs from the game. Each Minecraft version has its own implementation. */
public interface HHITGame {
	/** The item in the player's main hand, or {@code null} if it is empty. */
	HeldItem heldItem();

	/** Whether an item with this ID is registered. The ID may have a variant (see {@link ItemIds}). */
	boolean itemExists(String itemId);

	/** The IDs of all registered items, without variants. */
	Collection<String> itemIds();

	/** The item's name in the player's language, or the ID itself if the item is not registered. */
	String itemName(String itemId);

	/** The text of a language key, with its placeholders filled in. */
	String translate(String key, Object... arguments);

	/** Shows a line in the player's own chat. It may contain formatting codes. */
	void showMessage(String text);

	/** Opens the settings screen, once the chat screen has closed. */
	void openSettings();
}
