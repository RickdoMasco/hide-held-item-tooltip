package com.rickdomasco.hidehelditemtooltip;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** The {@code /hhit} command, without the parts that depend on the Minecraft version. */
public final class HHITCommand {
	private static final String RED = "\u00a7c";
	private static final String GREEN = "\u00a7a";
	private static final String YELLOW = "\u00a7e";
	private static final String GOLD = "\u00a76";
	private static final String AQUA = "\u00a7b";
	private static final String GRAY = "\u00a77";
	private static final String AIR = "minecraft:air";

	private final HHITSettings settings;
	private final HHITGame game;

	public HHITCommand(HHITSettings settings, HHITGame game) {
		this.settings = settings;
		this.game = game;
	}

	/** Runs {@code /hhit} with the words after it. */
	public void run(String... words) {
		String first = word(words, 0);
		switch (first) {
			case "":
				setEnabled(!settings.isHidingEnabled());
				break;
			case "on":
			case "off":
				setEnabled(first.equals("on"));
				break;
			case "settings":
				game.openSettings();
				break;
			case "category":
				category(word(words, 1), word(words, 2));
				break;
			case "renamed":
				renamed(word(words, 1));
				break;
			case "blacklist":
				blacklist(word(words, 1), words.length > 2 ? words[2] : null);
				break;
			default:
				showUsage();
		}
	}

	/** Suggestions for the last word, which may be unfinished or empty. */
	public List<String> complete(String... words) {
		String typed = word(words, words.length - 1);
		switch (words.length) {
			case 1:
				return startingWith(typed, "on", "off", "settings", "category", "renamed", "blacklist");
			case 2:
				switch (word(words, 0)) {
					case "category":
						return startingWith(typed, categoryIds());
					case "renamed":
						return startingWith(typed, "on", "off");
					case "blacklist":
						return startingWith(typed, "add", "remove", "list");
					default:
						return Collections.emptyList();
				}
			case 3:
				if (word(words, 0).equals("category"))
					return startingWith(typed, "on", "off");
				if (!word(words, 0).equals("blacklist"))
					return Collections.emptyList();
				if (word(words, 1).equals("add"))
					return itemsStartingWith(typed, game.itemIds());
				return word(words, 1).equals("remove")
						? itemsStartingWith(typed, blacklistedItemIds())
						: Collections.<String>emptyList();
			default:
				return Collections.emptyList();
		}
	}

	/** Turns hiding on or off and tells the player. Also used by the hotkey. */
	public void setEnabled(boolean enabled) {
		boolean saved = settings.setHidingEnabled(enabled);
		say(enabled ? GREEN : YELLOW, enabled ? "hhitmod.chat.hidden" : "hhitmod.chat.visible");
		reportSave(saved);
	}

	private void category(String name, String state) {
		HideCategory category = null;
		for (HideCategory candidate : HideCategory.values()) {
			if (candidate.id().equals(name))
				category = candidate;
		}
		if (category == null || !isOnOffOrEmpty(state)) {
			showCategories();
			return;
		}
		boolean hide = state.isEmpty() ? !settings.isCategoryHidden(category) : state.equals("on");
		boolean saved = settings.setCategoryHidden(category, hide);
		say(hide ? GREEN : YELLOW, hide ? "hhitmod.chat.category.hidden" : "hhitmod.chat.category.visible",
				game.translate(category.translationKey()));
		reportSave(saved);
	}

	private void renamed(String state) {
		if (!isOnOffOrEmpty(state)) {
			showUsage();
			return;
		}
		boolean show = state.isEmpty() ? !settings.isShowRenamedItems() : state.equals("on");
		boolean saved = settings.setShowRenamedItems(show);
		say(show ? GREEN : YELLOW, show ? "hhitmod.chat.renamed.shown" : "hhitmod.chat.renamed.default");
		reportSave(saved);
	}

	private void blacklist(String action, String typedId) {
		switch (action) {
			case "add":
			case "remove":
				changeBlacklist(action.equals("add"), typedId);
				break;
			case "list":
				listBlacklist();
				break;
			default:
				game.showMessage(GOLD + game.translate("hhitmod.usage.blacklist_header"));
				blacklistUsageLines();
		}
	}

	private void changeBlacklist(boolean add, String typedId) {
		HHITBlacklist.Entry entry;
		if (typedId == null) {
			HeldItem held = game.heldItem();
			if (held == null) {
				say(RED, "hhitmod.chat.hold_item");
				return;
			}
			entry = held.toEntry();
		} else {
			String itemId = ItemIds.normalize(typedId);
			// Only adding checks the registry, so an entry for an item of a removed mod can still be removed.
			if (itemId == null || (add && (itemId.equals(AIR) || !game.itemExists(itemId)))) {
				say(RED, "hhitmod.chat.unknown_item", typedId);
				return;
			}
			entry = new HHITBlacklist.Entry(itemId, null);
		}

		HHITSettings.Change change = add ? settings.addToBlacklist(entry) : settings.removeFromBlacklist(entry);
		switch (change) {
			case CHANGED:
				say(GREEN, add ? "hhitmod.chat.blacklist.added" : "hhitmod.chat.blacklist.removed", describe(entry));
				break;
			case UNCHANGED:
				say(YELLOW, add ? "hhitmod.chat.blacklist.already" : "hhitmod.chat.blacklist.missing", describe(entry));
				break;
			default:
				reportSave(false);
		}
	}

	private void listBlacklist() {
		List<HHITBlacklist.Entry> entries = settings.blacklist();
		if (entries.isEmpty()) {
			say(YELLOW, "hhitmod.chat.blacklist.empty");
			return;
		}
		say(YELLOW, "hhitmod.chat.blacklist.header");
		for (HHITBlacklist.Entry entry : entries)
			game.showMessage(YELLOW + "- " + describe(entry));
	}

	/** The item's name in the player's language, plus its custom name if the entry has one. */
	private String describe(HHITBlacklist.Entry entry) {
		String name = game.itemName(entry.itemId());
		return entry.customName() == null ? name : game.translate("hhitmod.chat.entry.named", name, entry.customName());
	}

	private void showUsage() {
		game.showMessage(GOLD + game.translate("hhitmod.usage.header"));
		usageLine("/hhit", "hhitmod.usage.toggle");
		usageLine("/hhit on | off", "hhitmod.usage.on_off");
		usageLine("/hhit settings", "hhitmod.usage.settings");
		usageLine("/hhit category <name> [on | off]", "hhitmod.usage.category");
		usageLine("/hhit renamed [on | off]", "hhitmod.usage.renamed");
		blacklistUsageLines();
	}

	private void blacklistUsageLines() {
		usageLine("/hhit blacklist add | remove [item]", "hhitmod.usage.blacklist_add");
		usageLine("/hhit blacklist list", "hhitmod.usage.blacklist_list");
	}

	private void showCategories() {
		game.showMessage(GOLD + game.translate("hhitmod.usage.categories"));
		for (HideCategory category : HideCategory.values()) {
			boolean hidden = settings.isCategoryHidden(category);
			game.showMessage(AQUA + " " + category.id() + GRAY + " - " + (hidden ? GREEN : YELLOW)
					+ game.translate(hidden ? "hhitmod.usage.category.hidden" : "hhitmod.usage.category.visible"));
		}
		usageLine("/hhit category <name> [on | off]", "hhitmod.usage.category");
	}

	private void usageLine(String command, String key) {
		game.showMessage(AQUA + " " + command + GRAY + " - " + game.translate(key));
	}

	private void reportSave(boolean saved) {
		if (!saved)
			say(RED, "hhitmod.chat.save_failed");
	}

	private void say(String color, String key, Object... arguments) {
		game.showMessage(color + game.translate(key, arguments));
	}

	private List<String> blacklistedItemIds() {
		List<String> ids = new ArrayList<>();
		for (HHITBlacklist.Entry entry : settings.blacklist()) {
			if (entry.customName() == null)
				ids.add(entry.itemId());
		}
		return ids;
	}

	private static String word(String[] words, int index) {
		return index >= 0 && index < words.length ? words[index].toLowerCase(Locale.ROOT) : "";
	}

	private static boolean isOnOffOrEmpty(String state) {
		return state.isEmpty() || state.equals("on") || state.equals("off");
	}

	private static String[] categoryIds() {
		String[] ids = new String[HideCategory.values().length];
		for (HideCategory category : HideCategory.values())
			ids[category.ordinal()] = category.id();
		return ids;
	}

	private static List<String> startingWith(String typed, String... options) {
		List<String> matches = new ArrayList<>();
		for (String option : options) {
			if (option.startsWith(typed))
				matches.add(option);
		}
		return matches;
	}

	private static List<String> itemsStartingWith(String typed, Collection<String> ids) {
		List<String> matches = new ArrayList<>();
		for (String id : ids) {
			String lowerCase = id.toLowerCase(Locale.ROOT);
			if (!id.equals(AIR) && (lowerCase.startsWith(typed) || lowerCase.startsWith("minecraft:" + typed)))
				matches.add(id);
		}
		Collections.sort(matches);
		return matches;
	}
}
