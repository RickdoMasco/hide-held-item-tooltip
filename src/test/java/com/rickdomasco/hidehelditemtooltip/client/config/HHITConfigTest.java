package com.rickdomasco.hidehelditemtooltip.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HHITConfigTest {
	private static final String KEY = HHITConfig.HIDE_HELD_ITEM_TOOLTIP_KEY;

	@TempDir
	Path directory;

	private Path file() {
		return directory.resolve("hhitmod.properties");
	}

	@Test
	void missingFileUsesDefaults() {
		HHITConfig config = new HHITConfig(file());

		assertTrue(config.load());
		assertFalse(config.contains(KEY));
		assertTrue(config.getBoolean(KEY, true));
	}

	@Test
	void savedValuesSurviveReload() {
		HHITConfig config = new HHITConfig(file());
		config.load();
		config.setBoolean(KEY, false);
		assertTrue(config.save());

		HHITConfig reloaded = new HHITConfig(file());
		assertTrue(reloaded.load());
		assertFalse(reloaded.getBoolean(KEY, true));
	}

	@Test
	void readsFilesWrittenByVersion101() throws IOException {
		Files.writeString(file(), "#HHIT Mod client configuration\nhideHeldItemTooltip=false\n");

		HHITConfig config = new HHITConfig(file());
		assertTrue(config.load());
		assertFalse(config.getBoolean(KEY, true));
	}

	@Test
	void unknownKeysArePreservedOnSave() throws IOException {
		Files.writeString(file(), "hideHeldItemTooltip=true\nfutureOption=42\n");

		HHITConfig config = new HHITConfig(file());
		config.load();
		config.setBoolean(KEY, false);
		assertTrue(config.save());

		assertTrue(Files.readString(file()).contains("futureOption=42"));
	}

	@Test
	void corruptedFileIsMovedAsideAndSavingStillWorks() throws IOException {
		// A malformed \\u escape makes Properties.load throw IllegalArgumentException.
		Files.writeString(file(), "hideHeldItemTooltip=false\nbroken=\\u12\n");

		HHITConfig config = new HHITConfig(file());
		assertFalse(config.load());
		assertTrue(config.getBoolean(KEY, true), "defaults are used");
		assertTrue(Files.exists(directory.resolve("hhitmod.properties.broken")), "the broken file is kept");

		config.setBoolean(KEY, false);
		assertTrue(config.save());
		HHITConfig reloaded = new HHITConfig(file());
		assertTrue(reloaded.load());
		assertFalse(reloaded.getBoolean(KEY, true));
	}

	@Test
	void aBlockedFileIsNeverReplaced() throws IOException {
		// A folder in its place cannot be read as a file, like a file that another program has locked.
		Files.createDirectory(file());
		HHITConfig config = new HHITConfig(file());
		assertFalse(config.load());
		Files.delete(file());
		Files.writeString(file(), "hideHeldItemTooltip=false\n");

		config.setBoolean(KEY, true);
		assertFalse(config.save());
		HHITConfig reloaded = new HHITConfig(file());
		assertTrue(reloaded.load());
		assertFalse(reloaded.getBoolean(KEY, true), "the player's setting is kept");
	}

	@Test
	void saveLeavesNoTemporaryFiles() throws IOException {
		HHITConfig config = new HHITConfig(file());
		config.setBoolean(KEY, true);
		assertTrue(config.save());

		try (Stream<Path> files = Files.list(directory)) {
			assertEquals(1, files.count());
		}
	}
}
