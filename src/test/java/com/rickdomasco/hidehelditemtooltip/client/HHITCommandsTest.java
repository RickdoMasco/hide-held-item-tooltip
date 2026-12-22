package com.rickdomasco.hidehelditemtooltip.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
//? if >=1.19 {
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
//?} else {
/*import net.fabricmc.fabric.api.client.command.v1.FabricClientCommandSource;
*///?}
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

/** Translations are not loaded in unit tests, so messages read back as their translation keys. */
class HHITCommandsTest {
	private final List<String> feedback = new ArrayList<>();
	private final FabricClientCommandSource source = (FabricClientCommandSource) Proxy.newProxyInstance(
			FabricClientCommandSource.class.getClassLoader(),
			new Class<?>[] {FabricClientCommandSource.class},
			(proxy, method, arguments) -> {
				if (method.getName().equals("sendFeedback") || method.getName().equals("sendError"))
					feedback.add(((Component) arguments[0]).getString());
				return null;
			});

	private CommandDispatcher<FabricClientCommandSource> dispatcher() {
		CommandDispatcher<FabricClientCommandSource> dispatcher = new CommandDispatcher<>();
		HHITCommands.register(dispatcher);
		return dispatcher;
	}

	private String lastNode(String command) {
		ParseResults<FabricClientCommandSource> parse = dispatcher().parse(command, source);
		var nodes = parse.getContext().getNodes();
		return nodes.get(nodes.size() - 1).getNode().getName();
	}

	@Test
	void serverCommandsStayUnknownSoFabricForwardsThem() {
		// Fabric sends a command to the server only for dispatcherUnknownCommand / dispatcherParseException.
		for (String command : List.of("gamemode creative", "tp @s 0 64 0", "HHIT", "help")) {
			CommandSyntaxException exception = assertThrows(CommandSyntaxException.class,
					() -> dispatcher().execute(command, source), command);
			assertSame(CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand(), exception.getType(), command);
		}
	}

	@Test
	void subcommandsMatchRegardlessOfCase() {
		assertEquals("on", lastNode("hhit on"));
		assertEquals("on", lastNode("hhit ON"));
		assertEquals("off", lastNode("hhit oFf"));
		assertEquals("list", lastNode("hhit BlackList LIST"));
		assertEquals("add", lastNode("hhit blacklist add"));
		assertEquals("settings", lastNode("hhit Settings"));
		assertEquals("off", lastNode("hhit category Tools OFF"));
		assertEquals("food", lastNode("hhit CATEGORY food"));
		assertEquals("renamed", lastNode("hhit Renamed"));
		assertEquals("on", lastNode("hhit renamed ON"));
		assertEquals("unknown", lastNode("hhit category swords"), "a wrong category name shows the categories");
	}

	@Test
	void commandTreeHasNoAmbiguities() {
		List<String> ambiguities = new ArrayList<>();
		dispatcher().findAmbiguities((parent, child, sibling, inputs) ->
				ambiguities.add(child.getName() + " / " + sibling.getName() + " " + inputs));
		assertEquals(List.of(), ambiguities);
	}

	@Test
	void unknownSubcommandShowsUsage() throws CommandSyntaxException {
		assertEquals("unknown", lastNode("hhit gibberish please"));
		assertEquals(0, dispatcher().execute("hhit nope", source));
		assertEquals("hhitmod.usage.header", feedback.get(0));
		assertEquals(" /hhit on | off - hhitmod.usage.on_off", feedback.get(2));
	}

	@Test
	void incompleteOrWrongBlacklistCommandShowsBlacklistUsage() throws CommandSyntaxException {
		assertEquals(0, dispatcher().execute("hhit blacklist", source));
		assertEquals(0, dispatcher().execute("hhit BLACKLIST clear", source));
		assertEquals(List.of(
				"hhitmod.usage.blacklist_header",
				" /hhit blacklist add | remove [item] - hhitmod.usage.blacklist_add",
				" /hhit blacklist list - hhitmod.usage.blacklist_list"), feedback.subList(0, 3));
		assertEquals(feedback.subList(0, 3), feedback.subList(3, 6), "only the blacklist lines, both times");
		assertEquals("add", lastNode("hhit blacklist ADD"), "real subcommands still win");
	}

	@Test
	void blacklistTakesAnItemId() {
		assertEquals("item", lastNode("hhit blacklist add minecraft:diamond_sword"));
		assertEquals("item", lastNode("hhit blacklist ADD Diamond_Sword"));
		assertEquals("item", lastNode("hhit blacklist remove create:wrench"));
		assertEquals("add", lastNode("hhit blacklist add"), "without an ID it still uses the held item");
	}

	@Test
	void itemIdsAreNormalized() {
		assertEquals("minecraft:diamond_sword", HHITCommands.normalizeItemId("diamond_sword"));
		assertEquals("minecraft:diamond_sword", HHITCommands.normalizeItemId("minecraft:diamond_sword"));
		assertEquals("create:wrench", HHITCommands.normalizeItemId("create:wrench"));
		assertNull(HHITCommands.normalizeItemId("bad!id"));
		assertNull(HHITCommands.normalizeItemId(""));
	}

	@Test
	void malformedItemIdShowsAnErrorInsteadOfSaving() throws CommandSyntaxException {
		assertEquals(0, dispatcher().execute("hhit blacklist add bad!id", source));
		assertEquals(0, dispatcher().execute("hhit blacklist remove bad!id", source));
		assertEquals(List.of("hhitmod.chat.unknown_item", "hhitmod.chat.unknown_item"), feedback);
	}

	@Test
	void unknownItemIdIsNotAdded() throws CommandSyntaxException {
		Predicate<String> original = HHITCommands.itemExists;
		HHITCommands.itemExists = itemId -> false;
		try {
			assertEquals(0, dispatcher().execute("hhit blacklist add minecraft:not_an_item", source));
			assertEquals(List.of("hhitmod.chat.unknown_item"), feedback);
		} finally {
			HHITCommands.itemExists = original;
		}
	}
}
