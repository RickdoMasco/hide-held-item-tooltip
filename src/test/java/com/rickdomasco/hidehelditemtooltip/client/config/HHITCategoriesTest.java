package com.rickdomasco.hidehelditemtooltip.client.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HHITCategoriesTest {
	@TempDir
	Path directory;

	@Test
	void everyCategoryIsHiddenByDefault() {
		HHITCategories categories = HHITCategories.loadFrom(new HHITConfig(directory.resolve("missing.properties")));
		for (HideCategory category : HideCategory.values())
			assertTrue(categories.isHidden(category), category.id());
	}

	@Test
	void settingsSurviveSaveAndLoad() {
		Path file = directory.resolve("hhitmod.properties");
		HHITConfig config = new HHITConfig(file);
		HHITCategories categories = new HHITCategories();
		categories.setHidden(HideCategory.BLOCKS, false);
		categories.setHidden(HideCategory.FOOD, false);
		categories.saveTo(config);
		assertTrue(config.save());

		HHITConfig reloaded = new HHITConfig(file);
		assertTrue(reloaded.load());
		HHITCategories loaded = HHITCategories.loadFrom(reloaded);
		assertFalse(loaded.isHidden(HideCategory.BLOCKS));
		assertFalse(loaded.isHidden(HideCategory.FOOD));
		assertTrue(loaded.isHidden(HideCategory.TOOLS));
	}
}
