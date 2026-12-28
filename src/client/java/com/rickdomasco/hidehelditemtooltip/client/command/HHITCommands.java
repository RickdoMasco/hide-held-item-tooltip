package com.rickdomasco.hidehelditemtooltip.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.rickdomasco.hidehelditemtooltip.client.HHITModClient;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITCompat;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITText;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITBlacklist;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITSettings;
import com.rickdomasco.hidehelditemtooltip.client.config.HideCategory;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Registers the client-side {@code /hhit} command. {@code C} is the mod loader's command source, which is only
 * used to get a {@link HHITFeedback}.
 *
 * <p>The root {@code hhit} node is a plain literal on purpose. The mod loader only forwards a command to the
 * server when the client dispatcher reports it as unknown, so a custom argument at the root would
 * reject every server command. Subcommands below it are case-insensitive.
 */
public final class HHITCommands<C> {
	private static final String ITEM_ARGUMENT = "item";
	private static final String AIR = "minecraft:air";

	/** Whether an item ID exists in the item registry. A field so tests can run without the game registries. */
	static Predicate<String> itemExists = itemId -> HHITCompat.item(itemId) != Items.AIR;

	private final Function<C, HHITFeedback> feedback;

	private HHITCommands(Function<C, HHITFeedback> feedback) {
		this.feedback = feedback;
	}

	public static <C> void register(CommandDispatcher<C> dispatcher, Function<C, HHITFeedback> feedback) {
		new HHITCommands<>(feedback).register(dispatcher);
	}

	private HHITFeedback source(CommandContext<C> context) {
		return feedback.apply(context.getSource());
	}

	private void register(CommandDispatcher<C> dispatcher) {
		dispatcher.register(LiteralArgumentBuilder.<C>literal("hhit")
				.executes(context -> toggle(source(context)))
				.then(subcommand("on").executes(context -> setEnabled(source(context), true)))
				.then(subcommand("off").executes(context -> setEnabled(source(context), false)))
				.then(subcommand("settings").executes(context -> openSettings()))
				.then(categoryCommand())
				.then(subcommand("renamed")
						.executes(context -> setShowRenamed(source(context), !HHITModClient.settings().isShowRenamedItems()))
						.then(subcommand("on").executes(context -> setShowRenamed(source(context), true)))
						.then(subcommand("off").executes(context -> setShowRenamed(source(context), false))))
				.then(subcommand("blacklist")
						.executes(context -> showBlacklistUsage(source(context)))
						.then(subcommand("add").executes(context -> changeBlacklist(source(context), true))
								.then(itemArgument(HHITCommands::registeredItemIds)
										.executes(context -> changeBlacklistById(source(context), context.getArgument(ITEM_ARGUMENT, String.class), true))))
						.then(subcommand("remove").executes(context -> changeBlacklist(source(context), false))
								.then(itemArgument(HHITCommands::blacklistedItemIds)
										.executes(context -> changeBlacklistById(source(context), context.getArgument(ITEM_ARGUMENT, String.class), false))))
						.then(subcommand("list").executes(context -> listBlacklist(source(context))))
						.then(unknownSubcommand(HHITCommands::showBlacklistUsage, "add", "remove", "list")))
				.then(unknownSubcommand(HHITCommands::showUsage, "on", "off", "settings", "category", "renamed", "blacklist")));
	}

	/**
	 * Catches anything that is not one of the given subcommands and shows the usage, so a typo gets a
	 * readable hint instead of a Brigadier error. Rejecting the real names keeps Brigadier's ambiguity
	 * check quiet.
	 */
	private RequiredArgumentBuilder<C, String> unknownSubcommand(
			ToIntFunction<HHITFeedback> usage, String... known) {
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
		return RequiredArgumentBuilder.<C, String>argument("unknown", type)
				.executes(context -> usage.applyAsInt(source(context)));
	}

	/** A subcommand node that matches its name regardless of case. */
	private RequiredArgumentBuilder<C, String> subcommand(String name) {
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

	/**
	 * An item ID such as {@code minecraft:diamond_sword} or {@code diamond_sword}. It takes any word and
	 * leaves the checks to the command, so a typo gets a readable error instead of a Brigadier one.
	 */
	private RequiredArgumentBuilder<C, String> itemArgument(Supplier<Collection<String>> suggestions) {
		ArgumentType<String> type = new ArgumentType<>() {
			@Override
			public String parse(StringReader reader) {
				int start = reader.getCursor();
				while (reader.canRead() && reader.peek() != ' ')
					reader.skip();
				return reader.getString().substring(start, reader.getCursor()).toLowerCase(Locale.ROOT);
			}

			@Override
			public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
				String typed = builder.getRemainingLowerCase();
				for (String id : suggestions.get()) {
					if (id.startsWith(typed) || (id.startsWith("minecraft:") && id.startsWith(typed, "minecraft:".length())))
						builder.suggest(id);
				}
				return builder.buildFuture();
			}

			@Override
			public List<String> getExamples() {
				return List.of("minecraft:diamond_sword", "diamond_sword");
			}
		};
		return RequiredArgumentBuilder.argument(ITEM_ARGUMENT, type);
	}

	private static Collection<String> registeredItemIds() {
		List<String> ids = HHITCompat.itemIds();
		ids.remove(AIR);
		Collections.sort(ids);
		return ids;
	}

	/** The IDs of the entries that match every item of a type; {@code remove <item>} works on those. */
	private static Collection<String> blacklistedItemIds() {
		List<String> ids = new ArrayList<>();
		for (HHITBlacklist.Entry entry : HHITModClient.settings().blacklist()) {
			if (entry.customName() == null)
				ids.add(entry.itemId());
		}
		return ids;
	}

	/** The registry form of an item ID ({@code diamond_sword} becomes {@code minecraft:diamond_sword}), or {@code null}. */
	static String normalizeItemId(String input) {
		if (input == null || input.isBlank())
			return null;
		return HHITCompat.normalizeId(input);
	}

	private RequiredArgumentBuilder<C, String> categoryCommand() {
		RequiredArgumentBuilder<C, String> node = subcommand("category")
				.executes(context -> showCategories(source(context)));
		String[] ids = new String[HideCategory.values().length];
		for (HideCategory category : HideCategory.values()) {
			ids[category.ordinal()] = category.id();
			node.then(subcommand(category.id())
					.executes(context -> setCategoryHidden(source(context), category,
							!HHITModClient.settings().isCategoryHidden(category)))
					.then(subcommand("on").executes(context -> setCategoryHidden(source(context), category, true)))
					.then(subcommand("off").executes(context -> setCategoryHidden(source(context), category, false))));
		}
		return node.then(unknownSubcommand(HHITCommands::showCategories, ids));
	}

	private static int setCategoryHidden(HHITFeedback source, HideCategory category, boolean hide) {
		boolean saved = HHITModClient.settings().setCategoryHidden(category, hide);
		source.sendFeedback(HHITText.translatable(hide ? "hhitmod.chat.category.hidden" : "hhitmod.chat.category.visible",
				HHITText.translatable(category.translationKey())).withStyle(hide ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
		if (!saved) {
			source.sendError(HHITText.translatable(HHITSettings.SAVE_FAILED_KEY));
			return 0;
		}
		return 1;
	}

	private static int setShowRenamed(HHITFeedback source, boolean show) {
		boolean saved = HHITModClient.settings().setShowRenamedItems(show);
		source.sendFeedback(HHITText.translatable(show ? "hhitmod.chat.renamed.shown" : "hhitmod.chat.renamed.default")
				.withStyle(show ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
		if (!saved) {
			source.sendError(HHITText.translatable(HHITSettings.SAVE_FAILED_KEY));
			return 0;
		}
		return 1;
	}

	private static int showCategories(HHITFeedback source) {
		source.sendFeedback(HHITText.translatable("hhitmod.usage.categories").withStyle(ChatFormatting.GOLD));
		for (HideCategory category : HideCategory.values()) {
			boolean hidden = HHITModClient.settings().isCategoryHidden(category);
			source.sendFeedback(HHITText.literal(" " + category.id()).withStyle(ChatFormatting.AQUA)
					.append(HHITText.literal(" - ")).append(HHITText.translatable(hidden ? "hhitmod.usage.category.hidden" : "hhitmod.usage.category.visible")
							.withStyle(hidden ? ChatFormatting.GREEN : ChatFormatting.YELLOW)));
		}
		categoryUsageLine(source);
		return 0;
	}

	private static void categoryUsageLine(HHITFeedback source) {
		usageLine(source, "/hhit category <name> [on | off]", "hhitmod.usage.category");
	}

	private static int toggle(HHITFeedback source) {
		return setEnabled(source, !HHITModClient.settings().isHidingEnabled());
	}

	private static int setEnabled(HHITFeedback source, boolean enabled) {
		boolean saved = HHITModClient.settings().setHidingEnabled(enabled);
		showState(source, enabled);
		if (!saved) {
			source.sendError(HHITText.translatable(HHITSettings.SAVE_FAILED_KEY));
			return 0;
		}
		return 1;
	}

	private static int openSettings() {
		HHITModClient.requestSettingsScreen();
		return 1;
	}

	private static int changeBlacklist(HHITFeedback source, boolean add) {
		ItemStack stack = source.heldItem();
		if (stack.isEmpty()) {
			source.sendError(HHITText.translatable("hhitmod.chat.hold_item"));
			return 0;
		}

		HHITBlacklist.Entry entry = HHITModClient.entryOf(stack);
		return reportBlacklistChange(source, add, describe(entry), add
				? HHITModClient.settings().addToBlacklist(entry)
				: HHITModClient.settings().removeFromBlacklist(entry));
	}

	/**
	 * Adds or removes the entry for every item of a type. Only {@code add} checks that the item exists, so
	 * an entry for an item of a removed mod can still be removed.
	 */
	private static int changeBlacklistById(HHITFeedback source, String input, boolean add) {
		String itemId = normalizeItemId(input);
		if (itemId == null || (add && !itemExists.test(itemId))) {
			source.sendError(HHITText.translatable("hhitmod.chat.unknown_item", input));
			return 0;
		}

		HHITBlacklist.Entry entry = new HHITBlacklist.Entry(itemId, null);
		return reportBlacklistChange(source, add, describe(entry), add
				? HHITModClient.settings().addToBlacklist(entry)
				: HHITModClient.settings().removeFromBlacklist(entry));
	}

	private static int reportBlacklistChange(HHITFeedback source, boolean add, Component description,
			HHITSettings.Change change) {
		switch (change) {
			case CHANGED -> source.sendFeedback(HHITText.translatable(
					add ? "hhitmod.chat.blacklist.added" : "hhitmod.chat.blacklist.removed", description)
					.withStyle(ChatFormatting.GREEN));
			case UNCHANGED -> source.sendFeedback(HHITText.translatable(
					add ? "hhitmod.chat.blacklist.already" : "hhitmod.chat.blacklist.missing", description)
					.withStyle(ChatFormatting.YELLOW));
			case SAVE_FAILED -> source.sendError(HHITText.translatable(HHITSettings.SAVE_FAILED_KEY));
		}
		return change == HHITSettings.Change.SAVE_FAILED ? 0 : 1;
	}

	private static int listBlacklist(HHITFeedback source) {
		List<HHITBlacklist.Entry> entries = HHITModClient.settings().blacklist();
		if (entries.isEmpty()) {
			source.sendFeedback(HHITText.translatable("hhitmod.chat.blacklist.empty").withStyle(ChatFormatting.YELLOW));
			return 1;
		}

		source.sendFeedback(HHITText.translatable("hhitmod.chat.blacklist.header").withStyle(ChatFormatting.YELLOW));
		for (HHITBlacklist.Entry entry : entries)
			source.sendFeedback(HHITText.literal("- ").append(describe(entry)).withStyle(ChatFormatting.YELLOW));
		return entries.size();
	}

	private static int showUsage(HHITFeedback source) {
		source.sendFeedback(HHITText.translatable("hhitmod.usage.header").withStyle(ChatFormatting.GOLD));
		usageLine(source, "/hhit", "hhitmod.usage.toggle");
		usageLine(source, "/hhit on | off", "hhitmod.usage.on_off");
		usageLine(source, "/hhit settings", "hhitmod.usage.settings");
		categoryUsageLine(source);
		usageLine(source, "/hhit renamed [on | off]", "hhitmod.usage.renamed");
		blacklistUsageLines(source);
		return 0;
	}

	private static int showBlacklistUsage(HHITFeedback source) {
		source.sendFeedback(HHITText.translatable("hhitmod.usage.blacklist_header").withStyle(ChatFormatting.GOLD));
		blacklistUsageLines(source);
		return 0;
	}

	private static void blacklistUsageLines(HHITFeedback source) {
		usageLine(source, "/hhit blacklist add | remove [item]", "hhitmod.usage.blacklist_add");
		usageLine(source, "/hhit blacklist list", "hhitmod.usage.blacklist_list");
	}

	private static void usageLine(HHITFeedback source, String command, String descriptionKey) {
		source.sendFeedback(HHITText.literal(" " + command).withStyle(ChatFormatting.AQUA)
				.append(HHITText.literal(" - ").append(HHITText.translatable(descriptionKey))
						.withStyle(ChatFormatting.GRAY)));
	}

	/** The item's name in the player's language, plus its custom name if the entry has one. */
	private static Component describe(HHITBlacklist.Entry entry) {
		Item item = HHITCompat.item(entry.itemId());
		Component name = item == Items.AIR ? HHITText.literal(entry.itemId()) : HHITCompat.itemName(item);
		return entry.customName() == null
				? name
				: HHITText.translatable("hhitmod.chat.entry.named", name, entry.customName());
	}

	private static void showState(HHITFeedback source, boolean hidden) {
		source.sendFeedback(HHITText.translatable(hidden ? "hhitmod.chat.hidden" : "hhitmod.chat.visible")
				.withStyle(hidden ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
	}
}
