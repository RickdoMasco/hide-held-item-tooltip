package com.rickdomasco.hidehelditemtooltip.client.config;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HHITSettingsTest {
	private static final HHITBlacklist.Entry STONE = new HHITBlacklist.Entry("minecraft:stone", null);

	@TempDir
	Path directory;

	@Test
	void createsTheFileOnTheFirstStart() {
		HHITSettings.load(directory);
		assertTrue(Files.exists(directory.resolve("hhitmod.properties")));
	}

	@Test
	void doesNotReplaceAnUnreadableFile() throws IOException {
		Path file = directory.resolve("hhitmod.properties");
		byte[] broken = "blacklist=\\u00zz".getBytes(StandardCharsets.ISO_8859_1);
		Files.write(file, broken);
		HHITSettings.load(directory);
		assertFalse(Files.exists(file));
		assertArrayEquals(broken, Files.readAllBytes(directory.resolve("hhitmod.properties.broken")));
	}

	@Test
	void aChangeThatWasNotSavedDoesNotComeBack() throws IOException {
		Path file = directory.resolve("hhitmod.properties");
		HHITSettings settings = HHITSettings.load(directory);
		block(file);
		assertEquals(HHITSettings.Change.SAVE_FAILED, settings.addToBlacklist(STONE));
		unblock(file);
		assertTrue(settings.setShowRenamedItems(true));
		assertTrue(HHITSettings.load(directory).blacklist().isEmpty());

		assertEquals(HHITSettings.Change.CHANGED, settings.addToBlacklist(STONE));
		block(file);
		assertEquals(HHITSettings.Change.SAVE_FAILED, settings.removeFromBlacklist(STONE));
		unblock(file);
		assertTrue(settings.setShowRenamedItems(false));
		assertEquals(1, HHITSettings.load(directory).blacklist().size());
	}

	@Test
	void everySettingSurvivesSaveAndReload() {
		HHITSettings settings = HHITSettings.load(directory);
		assertTrue(settings.setHidingEnabled(false));
		assertTrue(settings.setShowRenamedItems(true));
		assertTrue(settings.setCategoryHidden(HideCategory.FOOD, false));
		assertEquals(HHITSettings.Change.CHANGED, settings.addToBlacklist(STONE));

		HHITSettings reloaded = HHITSettings.load(directory);
		assertFalse(reloaded.isHidingEnabled());
		assertTrue(reloaded.isShowRenamedItems());
		assertFalse(reloaded.isCategoryHidden(HideCategory.FOOD));
		assertTrue(reloaded.isCategoryHidden(HideCategory.TOOLS), "the other categories stay hidden");
		assertEquals(List.of(STONE), reloaded.blacklist());
	}

	@Test
	void readsAFileWrittenByVersion144() throws IOException {
		Files.write(directory.resolve("hhitmod.properties"), List.of(
				"#HHIT Mod client configuration",
				"#Wed Dec 23 09:00:00 CET 2026",
				"blacklist.entry.0.itemId=minecraft\\:torch",
				"blacklist.entry.1.customName=Excalibur",
				"blacklist.entry.1.itemId=minecraft\\:diamond_sword",
				"hideCategory.armor=false",
				"hideCategory.blocks=false",
				"hideCategory.food=false",
				"hideCategory.other=false",
				"hideCategory.tools=false",
				"hideCategory.weapons=false",
				"hideHeldItemTooltip=false",
				"showRenamedItems=true"));

		HHITSettings settings = HHITSettings.load(directory);
		assertFalse(settings.isHidingEnabled());
		assertTrue(settings.isShowRenamedItems());
		for (HideCategory category : HideCategory.values())
			assertFalse(settings.isCategoryHidden(category), category.id());
		assertEquals(List.of(new HHITBlacklist.Entry("minecraft:torch", null),
				new HHITBlacklist.Entry("minecraft:diamond_sword", "Excalibur")), settings.blacklist());
	}

	@Test
	void aChangeThatChangesNothingSaysSo() {
		HHITSettings settings = HHITSettings.load(directory);
		assertEquals(HHITSettings.Change.UNCHANGED, settings.removeFromBlacklist(STONE));
		assertEquals(HHITSettings.Change.CHANGED, settings.addToBlacklist(STONE));
		assertEquals(HHITSettings.Change.UNCHANGED, settings.addToBlacklist(STONE));
	}

	@Test
	void anEntryForATypeAlsoCoversRenamedItems() {
		HHITSettings settings = HHITSettings.load(directory);
		settings.addToBlacklist(STONE);
		settings.addToBlacklist(new HHITBlacklist.Entry("minecraft:diamond_sword", "Excalibur"));

		assertTrue(settings.isBlacklisted("minecraft:stone", null));
		assertTrue(settings.isBlacklisted("minecraft:stone", "My stone"));
		assertTrue(settings.isBlacklisted("minecraft:diamond_sword", "Excalibur"));
		assertFalse(settings.isBlacklisted("minecraft:diamond_sword", "Other"));
		assertFalse(settings.isBlacklisted("minecraft:diamond_sword", null));
	}

	/** A folder that is not empty cannot be replaced by the file, so saving fails on every system. */
	private static void block(Path file) throws IOException {
		Files.deleteIfExists(file);
		Files.createDirectory(file);
		Files.createFile(file.resolve("full"));
	}

	private static void unblock(Path file) throws IOException {
		Files.delete(file.resolve("full"));
		Files.delete(file);
	}
}
