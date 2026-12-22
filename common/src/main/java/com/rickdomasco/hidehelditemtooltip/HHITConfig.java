package com.rickdomasco.hidehelditemtooltip;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Client configuration stored as a properties file, by default {@code config/hhitmod.properties}.
 *
 * <p>Values are kept in memory and written back with {@link #save()}, so keys this version does not
 * know about are preserved. A file that cannot be read is moved aside to {@code <name>.broken} and the
 * defaults are used, so a corrupted file never blocks saving new settings.
 */
public final class HHITConfig {
	public static final String HIDE_HELD_ITEM_TOOLTIP_KEY = "hideHeldItemTooltip";
	public static final String SHOW_RENAMED_ITEMS_KEY = "showRenamedItems";

	private static final Logger LOGGER = LogManager.getLogger("hhitmod");

	private final Path file;
	private final Properties properties = new Properties();

	public HHITConfig(Path file) {
		this.file = file;
	}

	/** Reads the file. Returns {@code false} if it existed but could not be read. */
	public boolean load() {
		properties.clear();
		if (Files.notExists(file))
			return true;

		try (InputStream inputStream = Files.newInputStream(file)) {
			properties.load(inputStream);
			return true;
		} catch (IOException | IllegalArgumentException exception) {
			properties.clear();
			Path backup = file.resolveSibling(file.getFileName() + ".broken");
			LOGGER.warn("Failed to read HHIT config at " + file + ". Using defaults and moving it to " + backup + ".",
					exception);
			try {
				Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException moveException) {
				LOGGER.warn("Failed to move the unreadable HHIT config to " + backup + ".", moveException);
			}
			return false;
		}
	}

	public boolean contains(String key) {
		return properties.containsKey(key);
	}

	public boolean getBoolean(String key, boolean defaultValue) {
		String value = properties.getProperty(key);
		return value == null ? defaultValue : Boolean.parseBoolean(value.trim());
	}

	public void setBoolean(String key, boolean value) {
		properties.setProperty(key, Boolean.toString(value));
	}

	public String getString(String key) {
		return properties.getProperty(key);
	}

	public void setString(String key, String value) {
		properties.setProperty(key, value);
	}

	public Set<String> keys() {
		return properties.stringPropertyNames();
	}

	public void removeKeysStartingWith(String prefix) {
		properties.keySet().removeIf(key -> key.toString().startsWith(prefix));
	}

	/** Writes the file through a temporary file, so a crash never leaves it half written. */
	public boolean save() {
		try {
			Path directory = file.toAbsolutePath().getParent();
			Files.createDirectories(directory);
			Path temporary = Files.createTempFile(directory, file.getFileName().toString(), ".tmp");
			try {
				try (OutputStream outputStream = Files.newOutputStream(temporary)) {
					properties.store(outputStream, "HHIT Mod client configuration");
				}
				try {
					Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
				} catch (AtomicMoveNotSupportedException exception) {
					Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
				}
			} finally {
				Files.deleteIfExists(temporary);
			}
			return true;
		} catch (IOException exception) {
			LOGGER.warn("Failed to write HHIT config at " + file + ".", exception);
			return false;
		}
	}
}
