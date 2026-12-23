package com.rickdomasco.hidehelditemtooltip;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AimedItemsTest {
	private static final Set<String> NO_WEAPONS = Collections.singleton(Horn.class.getName());

	@Test
	void unknownItemsAreWeapons() {
		assertTrue(AimedItems.isWeapon(Gun.class));
		assertTrue(AimedItems.isWeapon(Gun.class, NO_WEAPONS));
	}

	@Test
	void listedItemsAndTheirSubclassesAreNoWeapons() {
		assertFalse(AimedItems.isWeapon(Horn.class, NO_WEAPONS));
		assertFalse(AimedItems.isWeapon(LoudHorn.class, NO_WEAPONS));
	}

	private static class Gun {
	}

	private static class Horn {
	}

	private static final class LoudHorn extends Horn {
	}
}
