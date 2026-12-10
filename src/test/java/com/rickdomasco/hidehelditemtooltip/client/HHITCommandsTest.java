package com.rickdomasco.hidehelditemtooltip.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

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
		assertEquals("unknown", lastNode("hhit settings please"));
		assertEquals(0, dispatcher().execute("hhit nope", source));
		assertEquals(3, feedback.size());
		assertEquals("HHI(N)T: use \"/hhit on\" or \"/hhit off\" to pick an option", feedback.get(1));
	}
}
