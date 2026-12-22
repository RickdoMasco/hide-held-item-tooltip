package com.rickdomasco.hidehelditemtooltip;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Messages read back as language keys followed by their arguments. */
class HHITCommandTest {
	private static final HeldItem LAPIS = new HeldItem("minecraft:dye:4", null, HideCategory.OTHER);

	@TempDir
	Path directory;

	private final List<String> chat = new ArrayList<>();
	private HeldItem held;
	private boolean settingsOpened;
	private HHITSettings settings;
	private HHITCommand command;

	@BeforeEach
	void setUp() {
		settings = HHITSettings.load(directory);
		command = new HHITCommand(settings, new HHITGame() {
			@Override
			public HeldItem heldItem() {
				return held;
			}

			@Override
			public boolean itemExists(String itemId) {
				return itemIds().contains(ItemIds.withoutVariant(itemId));
			}

			@Override
			public Collection<String> itemIds() {
				return Arrays.asList("minecraft:air", "minecraft:dye", "minecraft:diamond_sword", "TConstruct:pickaxe");
			}

			@Override
			public String itemName(String itemId) {
				return itemId;
			}

			@Override
			public String translate(String key, Object... arguments) {
				return arguments.length == 0 ? key : key + Arrays.toString(arguments);
			}

			@Override
			public void showMessage(String text) {
				chat.add(text.replaceAll("\u00a7.", ""));
			}

			@Override
			public void openSettings() {
				settingsOpened = true;
			}
		});
	}

	private String run(String line) {
		chat.clear();
		command.run(line.isEmpty() ? new String[0] : line.split(" "));
		return chat.isEmpty() ? null : chat.get(0);
	}

	@Test
	void togglesAndSaves() {
		assertEquals("hhitmod.chat.visible", run(""));
		assertFalse(settings.isHidingEnabled());
		assertEquals("hhitmod.chat.hidden", run("ON"));
		assertEquals("hhitmod.chat.visible", run("off"));
		assertFalse(HHITSettings.load(directory).isHidingEnabled(), "saved");
	}

	@Test
	void categoriesAndRenamed() {
		assertEquals("hhitmod.chat.category.visible[hhitmod.category.tools]", run("category Tools"));
		assertEquals("hhitmod.chat.category.hidden[hhitmod.category.tools]", run("category tools on"));
		assertEquals("hhitmod.usage.categories", run("category swords"));
		assertEquals("hhitmod.usage.categories", run("category tools maybe"));
		assertEquals("hhitmod.chat.renamed.shown", run("renamed"));
		assertEquals("hhitmod.chat.renamed.default", run("renamed off"));
	}

	@Test
	void blacklistsTheHeldItem() {
		assertEquals("hhitmod.chat.hold_item", run("blacklist add"));
		held = LAPIS;
		assertTrue(settings.shouldHide(LAPIS));
		assertEquals("hhitmod.chat.blacklist.added[minecraft:dye:4]", run("blacklist add"));
		assertFalse(settings.shouldHide(LAPIS));
		assertTrue(settings.shouldHide(new HeldItem("minecraft:dye:1", null, HideCategory.OTHER)), "other variants");
		assertEquals("hhitmod.chat.blacklist.already[minecraft:dye:4]", run("blacklist add"));
		assertEquals("hhitmod.chat.blacklist.removed[minecraft:dye:4]", run("blacklist remove"));
	}

	@Test
	void blacklistsById() {
		assertEquals("hhitmod.chat.unknown_item[nope]", run("blacklist add nope"));
		assertEquals("hhitmod.chat.unknown_item[air]", run("blacklist add air"));
		assertEquals("hhitmod.chat.blacklist.added[minecraft:dye]", run("blacklist add Dye"));
		assertFalse(settings.shouldHide(LAPIS), "an ID without a variant matches every variant");
		assertEquals("hhitmod.chat.blacklist.added[TConstruct:pickaxe]", run("blacklist add TConstruct:pickaxe"));
		assertEquals("hhitmod.chat.blacklist.header", run("blacklist list"));
		assertEquals(3, chat.size());
		assertEquals("hhitmod.chat.blacklist.missing[gone:item]", run("blacklist remove gone:item"));
	}

	@Test
	void renamedItemsMatchTheirExactName() {
		held = new HeldItem("minecraft:diamond_sword", "Excalibur", HideCategory.WEAPONS);
		run("blacklist add");
		assertFalse(settings.shouldHide(held));
		assertTrue(settings.shouldHide(new HeldItem("minecraft:diamond_sword", null, HideCategory.WEAPONS)));
	}

	@Test
	void automaticNamesAreBlacklistedButNotRenamed() {
		held = HeldItem.withAutomaticName("TConstruct:pickaxe", "Iron Pickaxe", HideCategory.TOOLS);
		run("renamed on");
		assertTrue(settings.shouldHide(held));
		run("blacklist add");
		assertFalse(settings.shouldHide(held));
		assertTrue(settings.shouldHide(
				HeldItem.withAutomaticName("TConstruct:pickaxe", "Stone Pickaxe", HideCategory.TOOLS)));
	}

	@Test
	void showsUsageAndOpensSettings() {
		assertEquals("hhitmod.usage.header", run("gibberish"));
		assertEquals("hhitmod.usage.blacklist_header", run("blacklist"));
		run("settings");
		assertTrue(settingsOpened);
	}

	@Test
	void completesTheLastWord() {
		assertEquals(Arrays.asList("on", "off"), command.complete("o"));
		assertEquals(Collections.singletonList("tools"), command.complete("category", "T"));
		assertEquals(Arrays.asList("add", "remove", "list"), command.complete("blacklist", ""));
		assertEquals(Collections.singletonList("minecraft:diamond_sword"), command.complete("blacklist", "add", "dia"));
		assertEquals(Collections.singletonList("TConstruct:pickaxe"), command.complete("blacklist", "add", "tcon"));
		assertEquals(Collections.emptyList(), command.complete("blacklist", "remove", ""));
		assertEquals(Collections.emptyList(), command.complete("on", ""));
	}

	@Test
	void normalizesIds() {
		assertEquals("minecraft:dye:4", ItemIds.normalize("dye:4"));
		assertEquals("minecraft:dye:4", ItemIds.normalize("minecraft:dye:4"));
		assertEquals("gregtech:gt.metaitem.01:32600", ItemIds.normalize("gregtech:gt.metaitem.01:32600"));
		assertEquals("gregtech:gt.metaitem.01", ItemIds.withoutVariant("gregtech:gt.metaitem.01:32600"));
		assertEquals(32600, ItemIds.variant("gregtech:gt.metaitem.01:32600"));
		assertEquals(-1, ItemIds.variant("minecraft:dye"));
		assertEquals(null, ItemIds.normalize(" "));
	}
}
