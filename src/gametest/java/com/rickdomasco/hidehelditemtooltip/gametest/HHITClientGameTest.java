package com.rickdomasco.hidehelditemtooltip.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import com.rickdomasco.hidehelditemtooltip.client.HHITHotkey;
import com.rickdomasco.hidehelditemtooltip.client.HHITModClient;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITBlacklist;
import com.rickdomasco.hidehelditemtooltip.client.screen.HHITScreens;
import com.rickdomasco.hidehelditemtooltip.client.screen.HHITSettingsScreen;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Plays a real game like a player would: types commands, presses keys and looks at screenshots to see whether the
 * item name is there. Start it with {@code ./gradlew :26.4.1:runClientGameTest}.
 */
public final class HHITClientGameTest implements FabricClientGameTest {
	// Hotbar slots, counted from 0 as in the game's code.
	private static final int SWORD = 0;
	private static final int RENAMED_SWORD = 1;
	private static final int BREAD = 2;
	private static final int EMPTY = 8;

	private ClientGameTestContext context;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		settingsScreenOpensFromTheTitleScreen();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getServer().runCommand("item replace entity @a hotbar.0 with diamond_sword");
			world.getServer().runCommand("item replace entity @a hotbar.1 with diamond_sword[custom_name='Excalibur']");
			world.getServer().runCommand("item replace entity @a hotbar.2 with bread");
			// Look straight down, so there is only grass behind the name.
			world.getServer().runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 90");
			// A narrow chat, so that its messages never reach the place where the name appears.
			context.runOnClient(client -> client.options.chatWidth().set(0.0));
			context.waitTicks(20);

			mainSwitch();
			hotkey();
			categories();
			renamedItems();
			blacklist();
			settingsCommandOpensTheScreen();
		}
	}

	/** Items are not ready before a world is loaded. A blacklist entry once made the screen crash here. */
	private void settingsScreenOpensFromTheTitleScreen() {
		HHITBlacklist.Entry entry = new HHITBlacklist.Entry("minecraft:diamond_sword", "Excalibur");
		context.runOnClient(client -> HHITModClient.settings().addToBlacklist(entry));
		context.setScreen(() -> HHITScreens.createSettingsScreen(null));
		context.waitTicks(5);
		context.waitForScreen(HHITSettingsScreen.class);
		context.takeScreenshot("settings-from-title-screen");
		context.setScreen(() -> null);
		context.runOnClient(client -> HHITModClient.settings().removeFromBlacklist(entry));
	}

	private void mainSwitch() {
		assertName(SWORD, false, "names are hidden by default");
		command("/hhit off");
		assertName(SWORD, true, "names are visible after /hhit off");
		assertName(BREAD, true, "food is visible too after /hhit off");
		command("/hhit on");
		assertName(SWORD, false, "names are hidden after /hhit on");
	}

	private void hotkey() {
		context.getInput().pressKey(HHITHotkey.key());
		assertName(SWORD, true, "names are visible after the hotkey");
		context.getInput().pressKey(HHITHotkey.key());
		assertName(SWORD, false, "names are hidden after pressing the hotkey again");
	}

	private void categories() {
		command("/hhit category weapons off");
		assertName(SWORD, true, "a weapon is visible when weapons are not hidden");
		assertName(BREAD, false, "food stays hidden when only weapons are visible");
		command("/hhit category weapons on");
	}

	private void renamedItems() {
		assertName(RENAMED_SWORD, false, "a renamed item is hidden by default");
		command("/hhit renamed on");
		assertName(RENAMED_SWORD, true, "a renamed item is visible with /hhit renamed on");
		assertName(SWORD, false, "an item without a custom name stays hidden with /hhit renamed on");
		command("/hhit renamed off");
		assertName(RENAMED_SWORD, false, "a renamed item is hidden after /hhit renamed off");
	}

	private void blacklist() {
		command("/hhit blacklist add diamond_sword");
		assertName(SWORD, true, "an item in the blacklist is visible");
		assertName(RENAMED_SWORD, true, "a blacklist entry for a type also covers renamed items");
		assertName(BREAD, false, "an item that is not in the blacklist stays hidden");
		command("/hhit blacklist remove diamond_sword");
		assertName(SWORD, false, "an item removed from the blacklist is hidden again");
	}

	/** The chat closes itself after a command and once took the settings screen with it. */
	private void settingsCommandOpensTheScreen() {
		command("/hhit settings");
		context.waitTicks(10);
		context.waitForScreen(HHITSettingsScreen.class);
		context.takeScreenshot("settings-in-game");
		context.setScreen(() -> null);
	}

	/** Types a command in the chat, like a player. */
	private void command(String command) {
		context.getInput().pressKey(options -> options.keyChat);
		context.waitTick();
		context.getInput().typeChars(command);
		context.getInput().pressKey(InputConstants.KEY_RETURN);
		context.waitTicks(3);
	}

	/** Switches to a hotbar slot and checks on a screenshot whether the name of the item appears. */
	private void assertName(int slot, boolean expected, String message) {
		context.getInput().pressKey(options -> options.keyHotbarSlots[EMPTY]);
		context.waitTicks(3);
		context.getInput().pressKey(options -> options.keyHotbarSlots[slot]);
		context.waitTicks(5);
		Path screenshot = context.takeScreenshot(message.replaceAll("[^a-z]+", "-"));
		if (isNameVisible(screenshot) != expected)
			throw new AssertionError("Expected: " + message + ". See " + screenshot);
	}

	/** Looks for white text just above the hotbar, in the middle of the picture. */
	private boolean isNameVisible(Path screenshot) {
		BufferedImage image;
		try {
			image = ImageIO.read(screenshot.toFile());
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
		int scale = context.computeOnClient(client -> (int) client.getWindow().getGuiScale());
		int whitePixels = 0;
		// In survival mode the name starts 59 pixels above the bottom edge and is 9 pixels high.
		for (int y = image.getHeight() - 60 * scale; y < image.getHeight() - 49 * scale; y++)
			for (int x = image.getWidth() / 2 - 30 * scale; x < image.getWidth() / 2 + 30 * scale; x++)
				if (isWhite(new Color(image.getRGB(x, y))))
					whitePixels++;
		return whitePixels > 0;
	}

	/** Some versions draw text in a white that is not completely white. */
	private static boolean isWhite(Color color) {
		return color.getRed() > 240 && color.getGreen() > 240 && color.getBlue() > 240;
	}
}
