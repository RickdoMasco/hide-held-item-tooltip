package com.rickdomasco.hidehelditemtooltip.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Settings screen, opened with {@code /hhit settings} or from Mod Menu: the hide toggle, the hotkey and
 * the list of items whose name stays visible.
 */
public class HHITSettingsScreen extends Screen {
	private static final int COLUMN_WIDTH = 150;
	private static final int GAP = 10;
	private static final int ROW_WIDTH = COLUMN_WIDTH * 2 + GAP;

	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
	private Button hotkeyButton;
	private final List<Button> categoryButtons = new ArrayList<>();
	private BlacklistList list;
	private boolean capturingHotkey;

	/** @param parent the screen to return to, or {@code null} to return to the game */
	public HHITSettingsScreen(Screen parent) {
		super(Component.translatable("hhitmod.settings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		layout.addTitleHeader(this.title, this.font);
		layout.addToFooter(Button.builder(Component.translatable("gui.done"), button -> onClose()).width(200).build());
		layout.visitWidgets(this::addRenderableWidget);
		layout.arrangeElements();

		int left = (this.width - ROW_WIDTH) / 2;
		int top = layout.getHeaderHeight() + 4;

		addRenderableWidget(Button.builder(hideLabel(), button -> {
			reportSave(HHITModClient.setHideHeldItemTooltipEnabled(!HHITModClient.isHideHeldItemTooltipEnabled()));
			button.setMessage(hideLabel());
			updateCategoryButtons();
		}).bounds(left, top, COLUMN_WIDTH, 20).build());

		hotkeyButton = addRenderableWidget(Button.builder(hotkeyLabel(), button -> {
			capturingHotkey = true;
			button.setMessage(hotkeyLabel());
		}).bounds(left + COLUMN_WIDTH + GAP, top, COLUMN_WIDTH, 20).build());
		hotkeyButton.setTooltip(Tooltip.create(Component.translatable("hhitmod.settings.hotkey.tooltip")));

		addRenderableWidget(new StringWidget(left, top + 28, ROW_WIDTH, 9,
				Component.translatable("hhitmod.settings.categories"), this.font));
		categoryButtons.clear();
		int categoryWidth = (ROW_WIDTH - 2 * GAP) / 3;
		for (HideCategory category : HideCategory.values()) {
			int column = category.ordinal() % 3;
			int row = category.ordinal() / 3;
			Button button = Button.builder(categoryLabel(category), b -> {
				reportSave(HHITModClient.setCategoryHidden(category, !HHITModClient.isCategoryHidden(category)));
				b.setMessage(categoryLabel(category));
			}).bounds(left + column * (categoryWidth + GAP), top + 40 + row * 24, categoryWidth, 20).build();
			categoryButtons.add(addRenderableWidget(button));
		}
		Button renamedButton = addRenderableWidget(Button.builder(renamedLabel(), button -> {
			reportSave(HHITModClient.setShowRenamedItemsEnabled(!HHITModClient.isShowRenamedItemsEnabled()));
			button.setMessage(renamedLabel());
		}).bounds(left, top + 88, ROW_WIDTH, 20).build());
		renamedButton.setTooltip(Tooltip.create(Component.translatable("hhitmod.settings.renamed.tooltip")));
		categoryButtons.add(renamedButton);
		updateCategoryButtons();

		addRenderableWidget(new StringWidget(left, top + 118, ROW_WIDTH, 9,
				Component.translatable("hhitmod.settings.blacklist"), this.font));

		int addButtonY = this.height - layout.getFooterHeight() - 24;
		int listY = top + 132;
		list = addRenderableWidget(new BlacklistList(addButtonY - 4 - listY, listY));

		Button addButton = addRenderableWidget(Button.builder(Component.translatable("hhitmod.settings.blacklist.add"),
				button -> {
					ItemStack held = heldItem();
					HHITModClient.BlacklistChange change = HHITModClient.addToBlacklist(held);
					if (change == HHITModClient.BlacklistChange.UNCHANGED)
						showFeedback(Component.translatable("hhitmod.chat.blacklist.already",
								HHITCommands.describe(new HHITBlacklist.Entry(HHITModClient.itemId(held),
										HHITModClient.customName(held)))));
					else if (change == HHITModClient.BlacklistChange.SAVE_FAILED)
						showSaveFailed();
					list.refresh();
				}).bounds(left, addButtonY, COLUMN_WIDTH, 20).build());
		addButton.active = !heldItem().isEmpty();
		addButton.setTooltip(Tooltip.create(Component.translatable(addButton.active
				? "hhitmod.settings.blacklist.add.tooltip"
				: "hhitmod.settings.blacklist.add.empty")));
	}

	/** Category and renamed-item buttons only matter while hiding is on, so they are greyed out otherwise. */
	private void updateCategoryButtons() {
		for (Button button : categoryButtons)
			button.active = HHITModClient.isHideHeldItemTooltipEnabled();
	}

	/**
	 * Reports the result of a setting change. A failed save keeps the button's new state but warns that
	 * it will be lost on restart.
	 */
	private void reportSave(boolean saved) {
		if (!saved)
			showSaveFailed();
	}

	private void showSaveFailed() {
		showFeedback(Component.translatable(HHITModClient.SAVE_FAILED_KEY));
	}

	/**
	 * Shows feedback as a toast, so long messages wrap on every supported version and nothing covers the
	 * blacklist. The screen can be opened from the title screen, where a chat message would not be seen.
	 */
	private void showFeedback(Component message) {
		Component title = Component.translatable("hhitmod.settings.title");
		SystemToast.SystemToastId id = new SystemToast.SystemToastId();
		//? if >=26.2 {
		/*SystemToast.add(this.minecraft.gui.toastManager(), id, title, message);
		*///?} else {
		this.minecraft.getToastManager().addToast(SystemToast.multiline(this.minecraft, id, title, message));
		//?}
	}

	private static Component categoryLabel(HideCategory category) {
		return CommonComponents.optionStatus(Component.translatable(category.translationKey()),
				HHITModClient.isCategoryHidden(category));
	}

	private static Component renamedLabel() {
		return CommonComponents.optionStatus(Component.translatable("hhitmod.settings.renamed"),
				HHITModClient.isShowRenamedItemsEnabled());
	}

	private ItemStack heldItem() {
		return this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getMainHandItem();
	}

	private static Component hideLabel() {
		return CommonComponents.optionStatus(Component.translatable("hhitmod.settings.hide"),
				HHITModClient.isHideHeldItemTooltipEnabled());
	}

	private Component hotkeyLabel() {
		Component key = HHITModClient.toggleKey().getTranslatedKeyMessage();
		if (capturingHotkey)
			key = Component.literal("> ").append(key.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
					.append(" <").withStyle(ChatFormatting.YELLOW);
		return CommonComponents.optionNameValue(Component.translatable("hhitmod.settings.hotkey"), key);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (capturingHotkey) {
			// Escape cancels instead of unbinding, so the hotkey cannot be lost by accident.
			if (!event.isEscape()) {
				KeyMapping key = HHITModClient.toggleKey();
				key.setKey(InputConstants.getKey(event));
				KeyMapping.resetMapping();
				this.minecraft.options.save();
			}
			capturingHotkey = false;
			hotkeyButton.setMessage(hotkeyLabel());
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	//? if >=26.4 {
	/*public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
	*///?} else {
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	//?}
		if (list.children().isEmpty())
			graphics.centeredText(this.font, Component.translatable("hhitmod.settings.blacklist.empty"),
					this.width / 2, list.getY() + 12, 0xFFA0A0A0);
	}

	@Override
	public void onClose() {
		HHITModClient.openScreen(parent);
	}

	private class BlacklistList extends ContainerObjectSelectionList<BlacklistList.Row> {
		BlacklistList(int height, int y) {
			super(HHITSettingsScreen.this.minecraft, HHITSettingsScreen.this.width, height, y, 24);
			refresh();
		}

		void refresh() {
			replaceEntries(HHITModClient.blacklistEntries().stream().map(Row::new).toList());
		}

		@Override
		public int getRowWidth() {
			return ROW_WIDTH;
		}

		private class Row extends ContainerObjectSelectionList.Entry<Row> {
			private final ItemStack icon;
			private final Component label;
			private final Button removeButton;

			Row(HHITBlacklist.Entry entry) {
				Identifier id = Identifier.tryParse(entry.itemId());
				Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(id);
				// Item components are bound only once a world is loaded; opening the screen from
				// the title screen (Mod Menu) must not build an ItemStack, so show the name alone.
				boolean componentsBound = item.builtInRegistryHolder().areComponentsBound();
				icon = item == Items.AIR || !componentsBound ? ItemStack.EMPTY : new ItemStack(item);
				Component name = item == Items.AIR
						? Component.literal(entry.itemId())
						: Component.translatable(item.getDescriptionId());
				label = entry.customName() == null
						? name
						: Component.empty().append(name)
								.append(Component.literal(" \"" + entry.customName() + "\"").withStyle(ChatFormatting.GRAY));
				removeButton = Button.builder(Component.translatable("hhitmod.settings.blacklist.remove"), button -> {
					HHITModClient.BlacklistChange change = HHITModClient.removeFromBlacklist(entry);
					if (change == HHITModClient.BlacklistChange.UNCHANGED)
						showFeedback(Component.translatable("hhitmod.chat.blacklist.missing", label));
					else if (change == HHITModClient.BlacklistChange.SAVE_FAILED)
						showSaveFailed();
					refresh();
				}).width(60).build();
				if (entry.customName() != null && !icon.isEmpty())
					icon.set(DataComponents.CUSTOM_NAME, Component.literal(entry.customName()));
			}

			@Override
			//? if >=26.4 {
			/*public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			*///?} else {
			public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered,
					float partialTick) {
			//?}
				int x = getContentX();
				int middle = getContentYMiddle();
				graphics.item(icon, x, middle - 8);
				graphics.text(HHITSettingsScreen.this.font, label, x + 22, middle - 4, 0xFFFFFFFF);
				removeButton.setPosition(getContentRight() - removeButton.getWidth(), middle - 10);
				//? if >=26.4 {
				/*removeButton.extractRenderState(graphics);
				*///?} else {
				removeButton.extractRenderState(graphics, mouseX, mouseY, partialTick);
				//?}
			}

			@Override
			public List<? extends GuiEventListener> children() {
				return List.of(removeButton);
			}

			@Override
			public List<? extends NarratableEntry> narratables() {
				return List.of(removeButton);
			}
		}
	}
}
