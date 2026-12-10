package com.rickdomasco.hidehelditemtooltip.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HHITBlacklistTest {
	@TempDir
	Path directory;

	@Test
	void matchesItemTypeAndExactCustomName() {
		HHITBlacklist blacklist = new HHITBlacklist();
		blacklist.add("minecraft:diamond_pickaxe", null);
		blacklist.add("minecraft:stick", "Builder's wand");

		assertTrue(blacklist.matches("minecraft:diamond_pickaxe", null));
		assertTrue(blacklist.matches("minecraft:diamond_pickaxe", "Fortune III"));
		assertTrue(blacklist.matches("minecraft:stick", "Builder's wand"));
		assertFalse(blacklist.matches("minecraft:stick", null));
		assertFalse(blacklist.matches("minecraft:stick", "Fighter's wand"));
		assertFalse(blacklist.matches("minecraft:diamond_axe", null));
	}

	@Test
	void removesOnlyTheMatchingEntry() {
		HHITBlacklist blacklist = new HHITBlacklist();
		blacklist.add("minecraft:stick", null);
		blacklist.add("minecraft:stick", "Builder's wand");

		assertTrue(blacklist.remove("minecraft:stick", null));
		assertTrue(blacklist.matches("minecraft:stick", "Builder's wand"));
		assertFalse(blacklist.matches("minecraft:stick", "Fighter's wand"));
		assertFalse(blacklist.remove("minecraft:stick", null), "removing twice changes nothing");
	}

	@Test
	void survivesSaveAndReloadWithoutTouchingOtherSettings() {
		Path file = directory.resolve("hhitmod.properties");
		HHITConfig config = new HHITConfig(file);
		config.setBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, false);

		HHITBlacklist blacklist = new HHITBlacklist();
		blacklist.add("minecraft:diamond_pickaxe", null);
		blacklist.add("minecraft:stick", "Builder's wand");
		blacklist.saveTo(config);
		assertTrue(config.save());

		HHITConfig reloaded = new HHITConfig(file);
		assertTrue(reloaded.load());
		HHITBlacklist loaded = HHITBlacklist.loadFrom(reloaded);
		assertFalse(reloaded.getBoolean(HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY, true));
		assertEquals(blacklist.entries(), loaded.entries(), "entries and their order are kept");
	}

	@Test
	void removedEntriesDoNotLeaveStaleKeys() {
		HHITConfig config = new HHITConfig(directory.resolve("hhitmod.properties"));
		HHITBlacklist blacklist = new HHITBlacklist();
		blacklist.add("minecraft:diamond_pickaxe", null);
		blacklist.add("minecraft:stick", "Builder's wand");
		blacklist.saveTo(config);

		blacklist.remove("minecraft:diamond_pickaxe", null);
		blacklist.saveTo(config);

		assertEquals(1, HHITBlacklist.loadFrom(config).entries().size());
		assertEquals(2, config.keys().size(), "only entry 0's itemId and customName remain");
	}

	@Test
	void ignoresHandEditedEntriesThatMakeNoSense() throws IOException {
		Path file = directory.resolve("hhitmod.properties");
		Files.writeString(file, """
				blacklist.entry.0.itemId=minecraft:stick
				blacklist.entry.x.itemId=minecraft:dirt
				blacklist.entry.1.itemId=
				blacklist.entry.2.customName=orphan name
				""");

		HHITConfig config = new HHITConfig(file);
		assertTrue(config.load());
		HHITBlacklist loaded = HHITBlacklist.loadFrom(config);
		assertEquals(1, loaded.entries().size());
		assertTrue(loaded.matches("minecraft:stick", null));
	}

	@Test
	void describesEntriesForChat() {
		assertEquals("minecraft:stick", new HHITBlacklist.Entry("minecraft:stick", null).description());
		assertEquals("minecraft:stick named \"Wand\"", new HHITBlacklist.Entry("minecraft:stick", "Wand").description());
	}
}
