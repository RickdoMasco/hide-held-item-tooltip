package com.rickdomasco.hidehelditemtooltip.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.rickdomasco.hidehelditemtooltip.client.HHITHotkey;
import com.rickdomasco.hidehelditemtooltip.client.HHITModClient;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITCompat;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITBlacklist;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITSettings;
import com.rickdomasco.hidehelditemtooltip.client.config.HideCategory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.11
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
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
	private HeaderAndFooterLayout layout;
	private Button hotkeyButton;
	private Button addButton;
	/** Shown under the title after a save failed, until the next change saves. */
	private Component saveError;
	private final List<Button> categoryButtons = new ArrayList<>();
	private BlacklistList list;
	private int listTop;
	private boolean capturingHotkey;

	/** @param parent the screen to return to, or {@code null} to return to the game */
	public HHITSettingsScreen(Screen parent) {
		super(Component.translatable("hhitmod.settings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		// init() runs again when the window is resized; a fresh layout keeps the old header and footer
		// widgets from being added a second time.
		layout = new HeaderAndFooterLayout(this);
		//? if >=1.20.5 {
		layout.addTitleHeader(this.title, this.font);
		//?} else {
		/*layout.addToHeader(new StringWidget(this.title, this.font));
		*///?}
		// "Add held item" sits in the footer next to "Done", so the list gets the rest of the height.
		//? if >=1.20.5 {
		LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		//?} else {
		/*LinearLayout footer = layout.addToFooter(
				new LinearLayout(COLUMN_WIDTH * 2 + 8, 20, LinearLayout.Orientation.HORIZONTAL));
		*///?}
		addButton = footer.addChild(Button.builder(Component.translatable("hhitmod.settings.blacklist.add"),
				button -> {
					saved(HHITModClient.settings().addToBlacklist(HHITModClient.entryOf(heldItem()))
							!= HHITSettings.Change.SAVE_FAILED);
					list.refresh();
				}).width(COLUMN_WIDTH).build());
		footer.addChild(Button.builder(Component.translatable("gui.done"), button -> onClose()).width(COLUMN_WIDTH).build());
		layout.visitWidgets(this::addRenderableWidget);
		layout.arrangeElements();

		int left = (this.width - ROW_WIDTH) / 2;
		int top = layout.getHeaderHeight() + 4;

		addRenderableWidget(Button.builder(hideLabel(), button -> {
			saved(HHITModClient.settings().setHidingEnabled(!HHITModClient.settings().isHidingEnabled()));
			button.setMessage(hideLabel());
			updateCategoryButtons();
		}).bounds(left, top, COLUMN_WIDTH, 20).build());

		hotkeyButton = addRenderableWidget(Button.builder(hotkeyLabel(), button -> {
			capturingHotkey = true;
			button.setMessage(hotkeyLabel());
		}).bounds(left + COLUMN_WIDTH + GAP, top, COLUMN_WIDTH, 20).build());
		hotkeyButton.setTooltip(Tooltip.create(Component.translatable("hhitmod.settings.hotkey.tooltip")));

		addRenderableWidget(sectionLabel(left, top + 24, "hhitmod.settings.categories"));
		categoryButtons.clear();
		int categoryWidth = (ROW_WIDTH - 2 * GAP) / 3;
		for (HideCategory category : HideCategory.values()) {
			int column = category.ordinal() % 3;
			int row = category.ordinal() / 3;
			Button button = Button.builder(categoryLabel(category), b -> {
				saved(HHITModClient.settings().setCategoryHidden(category,
						!HHITModClient.settings().isCategoryHidden(category)));
				b.setMessage(categoryLabel(category));
			}).bounds(left + column * (categoryWidth + GAP), top + 36 + row * 24, categoryWidth, 20).build();
			categoryButtons.add(addRenderableWidget(button));
		}
		Button renamedButton = addRenderableWidget(Button.builder(renamedLabel(), button -> {
			saved(HHITModClient.settings().setShowRenamedItems(!HHITModClient.settings().isShowRenamedItems()));
			button.setMessage(renamedLabel());
		}).bounds(left, top + 84, ROW_WIDTH, 20).build());
		renamedButton.setTooltip(Tooltip.create(Component.translatable("hhitmod.settings.renamed.tooltip")));
		categoryButtons.add(renamedButton);
		updateCategoryButtons();

		addRenderableWidget(sectionLabel(left, top + 112, "hhitmod.settings.blacklist"));

		listTop = top + 124;
		list = addRenderableWidget(new BlacklistList(this.height - layout.getFooterHeight() - listTop, listTop));
	}

	private StringWidget sectionLabel(int x, int y, String key) {
		StringWidget label = new StringWidget(x, y, ROW_WIDTH, 9, Component.translatable(key), this.font);
		// Older versions center the text by default.
		//? if <1.21.11
		/*label.alignLeft();*/
		return label;
	}

	/** Records whether the last change was saved, so a failure is shown instead of being lost on restart. */
	private void saved(boolean saved) {
		saveError = saved ? null : Component.translatable(HHITSettings.SAVE_FAILED_KEY).withStyle(ChatFormatting.RED);
	}

	/** "Add held item" works only with an item in hand that is not in the list yet. */
	private void updateAddButton() {
		ItemStack held = heldItem();
		String reason = held.isEmpty() ? "hhitmod.settings.blacklist.add.empty"
				: HHITModClient.settings().blacklist().contains(HHITModClient.entryOf(held))
						? "hhitmod.settings.blacklist.add.already"
				: null;
		addButton.active = reason == null;
		addButton.setTooltip(Tooltip.create(Component.translatable(reason == null ? "hhitmod.settings.blacklist.add.tooltip" : reason)));
	}

	/** Category and renamed-item buttons only matter while hiding is on, so they are greyed out otherwise. */
	private void updateCategoryButtons() {
		for (Button button : categoryButtons)
			button.active = HHITModClient.settings().isHidingEnabled();
	}

	private static Component categoryLabel(HideCategory category) {
		return CommonComponents.optionStatus(Component.translatable(category.translationKey()),
				HHITModClient.settings().isCategoryHidden(category));
	}

	private static Component renamedLabel() {
		return CommonComponents.optionStatus(Component.translatable("hhitmod.settings.renamed"),
				HHITModClient.settings().isShowRenamedItems());
	}

	private ItemStack heldItem() {
		return this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getMainHandItem();
	}

	private static Component hideLabel() {
		return CommonComponents.optionStatus(Component.translatable("hhitmod.settings.hide"),
				HHITModClient.settings().isHidingEnabled());
	}

	private Component hotkeyLabel() {
		Component key = HHITHotkey.key().getTranslatedKeyMessage();
		if (capturingHotkey)
			key = Component.literal("> ").append(key.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
					.append(" <").withStyle(ChatFormatting.YELLOW);
		return CommonComponents.optionNameValue(Component.translatable("hhitmod.settings.hotkey"), key);
	}

	@Override
	//? if >=1.21.11 {
	public boolean keyPressed(KeyEvent event) {
		boolean escape = event.isEscape();
		InputConstants.Key pressed = InputConstants.getKey(event);
	//?} else {
	/*public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		boolean escape = keyCode == InputConstants.KEY_ESCAPE;
		InputConstants.Key pressed = InputConstants.getKey(keyCode, scanCode);
	*///?}
		if (capturingHotkey) {
			// Escape cancels instead of unbinding, so the hotkey cannot be lost by accident.
			if (!escape) {
				KeyMapping key = HHITHotkey.key();
				key.setKey(pressed);
				KeyMapping.resetMapping();
				this.minecraft.options.save();
			}
			capturingHotkey = false;
			hotkeyButton.setMessage(hotkeyLabel());
			return true;
		}
		//? if >=1.21.11 {
		return super.keyPressed(event);
		//?} else {
		/*return super.keyPressed(keyCode, scanCode, modifiers);
		*///?}
	}

	@Override
	//? if >=26.4 {
	/*public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
	*///?} else if >=26.1 {
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	//?} else {
	/*public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		drawOldBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
	*///?}
		if (saveError != null)
			drawCentered(graphics, saveError, layout.getHeaderHeight() - 10, 0xFFFFFFFF);
		if (list.children().isEmpty())
			drawCentered(graphics, Component.translatable("hhitmod.settings.blacklist.empty"), listTop + 12, 0xFFA0A0A0);
	}

	//? if <26.1 {
	/*private void drawOldBackground(GuiGraphics graphics) {
		// Since 1.20.2 screens draw their background by themselves.
		//? if <1.20.2
		renderBackground(graphics);
	}
	*///?}

	//? if >=26.1 {
	private void drawCentered(GuiGraphicsExtractor graphics, Component text, int y, int color) {
		graphics.centeredText(this.font, text, this.width / 2, y, color);
	//?} else {
	/*private void drawCentered(GuiGraphics graphics, Component text, int y, int color) {
		graphics.drawCenteredString(this.font, text, this.width / 2, y, color);
	*///?}
	}

	@Override
	public void onClose() {
		HHITModClient.openScreen(parent);
	}

	private class BlacklistList extends ContainerObjectSelectionList<BlacklistList.Row> {
		BlacklistList(int height, int y) {
			//? if >=1.20.5 {
			super(HHITSettingsScreen.this.minecraft, HHITSettingsScreen.this.width, height, y, 24);
			//?} else {
			/*super(HHITSettingsScreen.this.minecraft, HHITSettingsScreen.this.width, HHITSettingsScreen.this.height,
					y, y + height, 24);
			// Otherwise the list paints dirt over the buttons above and below it.
			setRenderBackground(false);
			setRenderTopAndBottom(false);
			*///?}
			refresh();
		}

		void refresh() {
			replaceEntries(HHITModClient.settings().blacklist().stream().map(Row::new).toList());
			if (addButton != null)
				updateAddButton();
		}

		@Override
		public int getRowWidth() {
			return ROW_WIDTH;
		}

		//? if <1.20.5 {
		/*// The default position is made for narrower rows and would cover the remove buttons.
		@Override
		protected int getScrollbarPosition() {
			return getRowRight() + 6;
		}
		*///?}

		private class Row extends ContainerObjectSelectionList.Entry<Row> {
			private final ItemStack icon;
			private final Component label;
			private final Button removeButton;

			Row(HHITBlacklist.Entry entry) {
				Item item = HHITCompat.item(entry.itemId());
				// On the title screen (Mod Menu) an ItemStack may not be available yet: show the name alone.
				icon = item == Items.AIR || !HHITCompat.canCreateStack(item) ? ItemStack.EMPTY : new ItemStack(item);
				Component name = item == Items.AIR
						? Component.literal(entry.itemId())
						: Component.translatable(item.getDescriptionId());
				label = entry.customName() == null
						? name
						: Component.empty().append(name)
								.append(Component.literal(" \"" + entry.customName() + "\"").withStyle(ChatFormatting.GRAY));
				removeButton = Button.builder(Component.translatable("hhitmod.settings.blacklist.remove"), button -> {
					saved(HHITModClient.settings().removeFromBlacklist(entry) != HHITSettings.Change.SAVE_FAILED);
					refresh();
				}).width(60).build();
				if (entry.customName() != null && !icon.isEmpty())
					HHITCompat.setCustomName(icon, entry.customName());
			}

			@Override
			//? if >=26.4 {
			/*public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			*///?} else if >=26.1 {
			public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered,
					float partialTick) {
			//?} else if >=1.21.11 {
			/*public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			*///?} else {
			/*public void render(GuiGraphics graphics, int index, int rowTop, int rowLeft, int rowWidth, int rowHeight,
					int mouseX, int mouseY, boolean hovered, float partialTick) {
			*///?}
				//? if >=1.21.11 {
				int x = getContentX();
				int right = getContentRight();
				int middle = getContentYMiddle();
				//?} else {
				/*int x = rowLeft;
				int right = rowLeft + rowWidth - 4;
				int middle = rowTop + rowHeight / 2;
				*///?}
				//? if >=26.1 {
				graphics.item(icon, x, middle - 8);
				graphics.text(HHITSettingsScreen.this.font, label, x + 22, middle - 4, 0xFFFFFFFF);
				//?} else {
				/*graphics.renderItem(icon, x, middle - 8);
				graphics.drawString(HHITSettingsScreen.this.font, label, x + 22, middle - 4, 0xFFFFFFFF);
				*///?}
				removeButton.setPosition(right - removeButton.getWidth(), middle - 10);
				//? if >=26.4 {
				/*removeButton.extractRenderState(graphics);
				*///?} else if >=26.1 {
				removeButton.extractRenderState(graphics, mouseX, mouseY, partialTick);
				//?} else {
				/*removeButton.render(graphics, mouseX, mouseY, partialTick);
				*///?}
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
