package com.rickdomasco.hidehelditemtooltip.client;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HideRuleTest {
	@Test
	void hidesOnlyWhenEveryRuleAgrees() {
		assertTrue(HideRule.shouldHide(true, true, false, false, false));
		assertFalse(HideRule.shouldHide(false, true, false, false, false), "hiding turned off");
		assertFalse(HideRule.shouldHide(true, false, false, false, false), "category shown");
		assertFalse(HideRule.shouldHide(true, true, true, false, false), "in the blacklist");
	}

	@Test
	void renamedItemsStayHiddenUnlessTheOptionIsOn() {
		assertTrue(HideRule.shouldHide(true, true, false, true, false), "option off: renamed items follow the rules");
		assertFalse(HideRule.shouldHide(true, true, false, true, true), "option on: renamed items are shown");
		assertTrue(HideRule.shouldHide(true, true, false, false, true), "option on: other items are still hidden");
	}
}
