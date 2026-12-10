package com.rickdomasco.hidehelditemtooltip.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Registers the client-side {@code /hhit} command.
 *
 * <p>The root {@code hhit} node is a plain literal on purpose. Fabric only forwards a command to the
 * server when the client dispatcher reports it as unknown, so a custom argument at the root would
 * reject every server command. Subcommands below it are case-insensitive.
 */
public final class HHITCommands {
	private static final List<String> SUBCOMMANDS = List.of("on", "off", "blacklist");

	private HHITCommands() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(ClientCommands.literal("hhit")
				.executes(context -> toggle(context.getSource()))
				.then(subcommand("on").executes(context -> setEnabled(context.getSource(), true)))
				.then(subcommand("off").executes(context -> setEnabled(context.getSource(), false)))
				.then(subcommand("blacklist")
						.then(subcommand("add").executes(context -> changeBlacklist(context.getSource(), true)))
						.then(subcommand("remove").executes(context -> changeBlacklist(context.getSource(), false)))
						.then(subcommand("list").executes(context -> listBlacklist(context.getSource()))))
				.then(RequiredArgumentBuilder.<FabricClientCommandSource, String>argument("unknown", unknownSubcommand())
						.executes(context -> showUsage(context.getSource()))));
	}

	/**
	 * Accepts any input that is not a known subcommand, so that a typo shows the usage hint instead of a
	 * Brigadier error. Rejecting the real names keeps Brigadier's ambiguity check quiet.
	 */
	private static ArgumentType<String> unknownSubcommand() {
		return new ArgumentType<>() {
			@Override
			public String parse(StringReader reader) throws CommandSyntaxException {
				int start = reader.getCursor();
				String input = reader.getRemaining();
				String firstWord = input.split(" ", 2)[0];
				if (SUBCOMMANDS.stream().anyMatch(firstWord::equalsIgnoreCase)) {
					throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
				}
				reader.setCursor(start + input.length());
				return input;
			}

			@Override
			public List<String> getExamples() {
				return List.of("?");
			}
		};
	}

	/** A subcommand node that matches its name regardless of case. */
	static RequiredArgumentBuilder<FabricClientCommandSource, String> subcommand(String name) {
		ArgumentType<String> type = new ArgumentType<>() {
			@Override
			public String parse(StringReader reader) throws CommandSyntaxException {
				int start = reader.getCursor();
				String input = reader.readUnquotedString();
				if (!input.equalsIgnoreCase(name)) {
					reader.setCursor(start);
					throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect().createWithContext(reader, name);
				}
				return name;
			}

			@Override
			public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
				return name.startsWith(builder.getRemainingLowerCase())
						? builder.suggest(name).buildFuture()
						: Suggestions.empty();
			}

			@Override
			public List<String> getExamples() {
				return List.of(name);
			}
		};
		return RequiredArgumentBuilder.argument(name, type);
	}

	private static int toggle(FabricClientCommandSource source) {
		return setEnabled(source, !HHITModClient.isHideHeldItemTooltipEnabled());
	}

	private static int setEnabled(FabricClientCommandSource source, boolean enabled) {
		boolean saved = HHITModClient.setHideHeldItemTooltipEnabled(enabled);
		showState(source, enabled);
		if (!saved) {
			source.sendError(Component.literal(HHITModClient.SAVE_FAILED_MESSAGE));
			return 0;
		}
		return 1;
	}

	private static int changeBlacklist(FabricClientCommandSource source, boolean add) {
		ItemStack stack = source.getPlayer().getMainHandItem();
		if (stack.isEmpty()) {
			source.sendError(Component.literal("HHIT: hold an item in your main hand first"));
			return 0;
		}

		String description = new HHITBlacklist.Entry(HHITModClient.itemId(stack), HHITModClient.customName(stack))
				.description();
		HHITModClient.BlacklistChange change = add
				? HHITModClient.addToBlacklist(stack)
				: HHITModClient.removeFromBlacklist(stack);
		switch (change) {
			case CHANGED -> source.sendFeedback(Component.literal(
					(add ? "HHIT: the name of " : "HHIT: removed the exception for ") + description
							+ (add ? " will stay visible" : ""))
					.withStyle(ChatFormatting.GREEN));
			case UNCHANGED -> source.sendFeedback(Component.literal(
					(add ? "HHIT: already an exception: " : "HHIT: no exception for ") + description)
					.withStyle(ChatFormatting.YELLOW));
			case SAVE_FAILED -> source.sendError(Component.literal(HHITModClient.SAVE_FAILED_MESSAGE));
		}
		return change == HHITModClient.BlacklistChange.SAVE_FAILED ? 0 : 1;
	}

	private static int listBlacklist(FabricClientCommandSource source) {
		List<HHITBlacklist.Entry> entries = HHITModClient.blacklistEntries();
		if (entries.isEmpty()) {
			source.sendFeedback(Component.literal("HHIT: no exceptions saved").withStyle(ChatFormatting.YELLOW));
			return 1;
		}

		source.sendFeedback(Component.literal("HHIT: these names stay visible:").withStyle(ChatFormatting.YELLOW));
		for (HHITBlacklist.Entry entry : entries)
			source.sendFeedback(Component.literal("- " + entry.description()).withStyle(ChatFormatting.YELLOW));
		return entries.size();
	}

	private static int showUsage(FabricClientCommandSource source) {
		source.sendFeedback(Component.literal("HHI(N)T: use \"/hhit\" to swap between hidden and visible tooltips")
				.withStyle(ChatFormatting.RED));
		source.sendFeedback(Component.literal("HHI(N)T: use \"/hhit on\" or \"/hhit off\" to pick an option")
				.withStyle(ChatFormatting.RED));
		source.sendFeedback(Component.literal("HHI(N)T: use \"/hhit blacklist add|remove|list\" to keep some names visible")
				.withStyle(ChatFormatting.RED));
		return 0;
	}

	private static void showState(FabricClientCommandSource source, boolean hidden) {
		source.sendFeedback(Component.literal(hidden ? "HHIT: tooltip hidden" : "HHIT: tooltip visible")
				.withStyle(hidden ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
	}
}
