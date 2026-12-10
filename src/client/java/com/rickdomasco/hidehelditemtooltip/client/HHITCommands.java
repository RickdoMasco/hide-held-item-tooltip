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
import java.util.function.ToIntFunction;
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

	private HHITCommands() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(ClientCommands.literal("hhit")
				.executes(context -> toggle(context.getSource()))
				.then(subcommand("on").executes(context -> setEnabled(context.getSource(), true)))
				.then(subcommand("off").executes(context -> setEnabled(context.getSource(), false)))
				.then(subcommand("settings").executes(context -> openSettings()))
				.then(categoryCommand())
				.then(subcommand("blacklist")
						.executes(context -> showBlacklistUsage(context.getSource()))
						.then(subcommand("add").executes(context -> changeBlacklist(context.getSource(), true)))
						.then(subcommand("remove").executes(context -> changeBlacklist(context.getSource(), false)))
						.then(subcommand("list").executes(context -> listBlacklist(context.getSource())))
						.then(unknownSubcommand(HHITCommands::showBlacklistUsage, "add", "remove", "list")))
				.then(unknownSubcommand(HHITCommands::showUsage, "on", "off", "settings", "category", "blacklist")));
	}

	/**
	 * Catches anything that is not one of the given subcommands and shows the usage, so a typo gets a
	 * readable hint instead of a Brigadier error. Rejecting the real names keeps Brigadier's ambiguity
	 * check quiet.
	 */
	private static RequiredArgumentBuilder<FabricClientCommandSource, String> unknownSubcommand(
			ToIntFunction<FabricClientCommandSource> usage, String... known) {
		ArgumentType<String> type = new ArgumentType<>() {
			@Override
			public String parse(StringReader reader) throws CommandSyntaxException {
				int start = reader.getCursor();
				String input = reader.getRemaining();
				String firstWord = input.split(" ", 2)[0];
				for (String name : known) {
					if (firstWord.equalsIgnoreCase(name))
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
		return RequiredArgumentBuilder.<FabricClientCommandSource, String>argument("unknown", type)
				.executes(context -> usage.applyAsInt(context.getSource()));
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

	private static RequiredArgumentBuilder<FabricClientCommandSource, String> categoryCommand() {
		RequiredArgumentBuilder<FabricClientCommandSource, String> node = subcommand("category")
				.executes(context -> showCategories(context.getSource()));
		String[] ids = new String[HideCategory.values().length];
		for (HideCategory category : HideCategory.values()) {
			ids[category.ordinal()] = category.id();
			node.then(subcommand(category.id())
					.executes(context -> setCategoryHidden(context.getSource(), category,
							!HHITModClient.isCategoryHidden(category)))
					.then(subcommand("on").executes(context -> setCategoryHidden(context.getSource(), category, true)))
					.then(subcommand("off").executes(context -> setCategoryHidden(context.getSource(), category, false))));
		}
		return node.then(unknownSubcommand(HHITCommands::showCategories, ids));
	}

	private static int setCategoryHidden(FabricClientCommandSource source, HideCategory category, boolean hide) {
		boolean saved = HHITModClient.setCategoryHidden(category, hide);
		source.sendFeedback(Component.literal("HHIT: " + category.id() + " names "
				+ (hide ? "hidden" : "visible")).withStyle(hide ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
		if (!saved) {
			source.sendError(Component.literal(HHITModClient.SAVE_FAILED_MESSAGE));
			return 0;
		}
		return 1;
	}

	private static int showCategories(FabricClientCommandSource source) {
		source.sendFeedback(Component.literal("HHI(N)T: categories").withStyle(ChatFormatting.GOLD));
		for (HideCategory category : HideCategory.values()) {
			boolean hidden = HHITModClient.isCategoryHidden(category);
			source.sendFeedback(Component.literal(" " + category.id()).withStyle(ChatFormatting.AQUA)
					.append(Component.literal(hidden ? " - hidden" : " - visible")
							.withStyle(hidden ? ChatFormatting.GREEN : ChatFormatting.YELLOW)));
		}
		categoryUsageLine(source);
		return 0;
	}

	private static void categoryUsageLine(FabricClientCommandSource source) {
		usageLine(source, "/hhit category <name> [on | off]", "hide | show names of one category");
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

	private static int openSettings() {
		HHITModClient.requestSettingsScreen();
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
		source.sendFeedback(Component.literal("HHI(N)T: available commands").withStyle(ChatFormatting.GOLD));
		usageLine(source, "/hhit", "toggle hiding");
		usageLine(source, "/hhit on | off", "hide | show item names");
		usageLine(source, "/hhit settings", "open the settings screen");
		categoryUsageLine(source);
		blacklistUsageLines(source);
		return 0;
	}

	private static int showBlacklistUsage(FabricClientCommandSource source) {
		source.sendFeedback(Component.literal("HHI(N)T: blacklist commands").withStyle(ChatFormatting.GOLD));
		blacklistUsageLines(source);
		return 0;
	}

	private static void blacklistUsageLines(FabricClientCommandSource source) {
		usageLine(source, "/hhit blacklist add | remove", "keep the held item's name visible");
		usageLine(source, "/hhit blacklist list", "show the exceptions");
	}

	private static void usageLine(FabricClientCommandSource source, String command, String description) {
		source.sendFeedback(Component.literal(" " + command).withStyle(ChatFormatting.AQUA)
				.append(Component.literal(" - " + description).withStyle(ChatFormatting.GRAY)));
	}

	private static void showState(FabricClientCommandSource source, boolean hidden) {
		source.sendFeedback(Component.literal(hidden ? "HHIT: tooltip hidden" : "HHIT: tooltip visible")
				.withStyle(hidden ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
	}
}
