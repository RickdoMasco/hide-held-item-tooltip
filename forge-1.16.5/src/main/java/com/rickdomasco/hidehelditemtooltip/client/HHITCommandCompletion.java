package com.rickdomasco.hidehelditemtooltip.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.RootCommandNode;
import com.rickdomasco.hidehelditemtooltip.HHITCommand;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.command.ISuggestionProvider;

/** Tab completion for {@code /hhit}. */
final class HHITCommandCompletion {
	private HHITCommandCompletion() {
	}

	/**
	 * Adds {@code /hhit} to the command tree received from the server, which the chat only uses for suggestions.
	 * The server can send a new tree at any time, so this is called whenever the chat opens.
	 */
	static void addTo(ClientPlayNetHandler connection, HHITCommand command) {
		if (connection == null)
			return;
		RootCommandNode<ISuggestionProvider> root = connection.getCommands().getRoot();
		if (root.getChild("hhit") != null)
			return;

		root.addChild(LiteralArgumentBuilder.<ISuggestionProvider>literal("hhit")
				.executes(context -> 0)
				.then(RequiredArgumentBuilder.<ISuggestionProvider, String>argument("options", StringArgumentType.greedyString())
						.suggests((context, builder) -> suggest(command, builder))
						.executes(context -> 0))
				.build());
	}

	private static CompletableFuture<Suggestions> suggest(HHITCommand command, SuggestionsBuilder builder) {
		String typed = builder.getRemaining();
		SuggestionsBuilder lastWord = builder.createOffset(builder.getStart() + typed.lastIndexOf(' ') + 1);
		// The limit keeps the empty word after a final space.
		for (String suggestion : command.complete(typed.split(" +", -1)))
			lastWord.suggest(suggestion);
		return lastWord.buildFuture();
	}
}
