package com.rickdomasco.hidehelditemtooltip;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
