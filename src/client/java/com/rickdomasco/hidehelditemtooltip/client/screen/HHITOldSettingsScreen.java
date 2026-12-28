package com.rickdomasco.hidehelditemtooltip.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.rickdomasco.hidehelditemtooltip.client.HHITHotkey;
import com.rickdomasco.hidehelditemtooltip.client.HHITModClient;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITCompat;
import com.rickdomasco.hidehelditemtooltip.client.compat.HHITText;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITBlacklist;
import com.rickdomasco.hidehelditemtooltip.client.config.HHITSettings;
import com.rickdomasco.hidehelditemtooltip.client.config.HideCategory;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * {@link HHITSettingsScreen} for Minecraft before 1.20, which has none of the layout and tooltip classes
 * that screen uses. Only compiled for those versions (see build.gradle). Keep the two in step.
 */
public class HHITOldSettingsScreen extends Screen {
	private static final int COLUMN_WIDTH = 150;
	private static final int GAP = 10;
	private static final int ROW_WIDTH = COLUMN_WIDTH * 2 + GAP;
	private static final int HEADER_HEIGHT = 33;
	private static final int FOOTER_HEIGHT = 33;

	private final Screen parent;
	private Button hotkeyButton;
	private Button addButton;
	private String addTooltip;
	/** Shown under the title after a save failed, until the next change saves. */
	private Component saveError;
	private final List<Button> categoryButtons = new ArrayList<>();
	private BlacklistList list;
	private int left;
	private int top;
	private boolean capturingHotkey;

	/** @param parent the screen to return to, or {@code null} to return to the game */
	public HHITOldSettingsScreen(Screen parent) {
		super(HHITText.translatable("hhitmod.settings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		left = (this.width - ROW_WIDTH) / 2;
		top = HEADER_HEIGHT + 4;

		// Added first so the buttons and their tooltips are drawn over it.
		int listTop = top + 124;
		list = addRenderableWidget(new BlacklistList(listTop, this.height - FOOTER_HEIGHT));

		addRenderableWidget(new Button(left, top, COLUMN_WIDTH, 20, hideLabel(), button -> {
			saved(HHITModClient.settings().setHidingEnabled(!HHITModClient.settings().isHidingEnabled()));
			button.setMessage(hideLabel());
			updateCategoryButtons();
		}));

		hotkeyButton = addRenderableWidget(new Button(left + COLUMN_WIDTH + GAP, top, COLUMN_WIDTH, 20, hotkeyLabel(),
				button -> {
					capturingHotkey = true;
					button.setMessage(hotkeyLabel());
				}, tooltip("hhitmod.settings.hotkey.tooltip")));

		categoryButtons.clear();
		int categoryWidth = (ROW_WIDTH - 2 * GAP) / 3;
		for (HideCategory category : HideCategory.values()) {
			int column = category.ordinal() % 3;
			int row = category.ordinal() / 3;
			categoryButtons.add(addRenderableWidget(new Button(left + column * (categoryWidth + GAP), top + 36 + row * 24,
					categoryWidth, 20, categoryLabel(category), button -> {
						saved(HHITModClient.settings().setCategoryHidden(category,
								!HHITModClient.settings().isCategoryHidden(category)));
						button.setMessage(categoryLabel(category));
					})));
		}
		categoryButtons.add(addRenderableWidget(new Button(left, top + 84, ROW_WIDTH, 20, renamedLabel(), button -> {
			saved(HHITModClient.settings().setShowRenamedItems(!HHITModClient.settings().isShowRenamedItems()));
			button.setMessage(renamedLabel());
		}, tooltip("hhitmod.settings.renamed.tooltip"))));
		updateCategoryButtons();

		int footerY = this.height - FOOTER_HEIGHT + 7;
		addButton = addRenderableWidget(new Button(left, footerY, COLUMN_WIDTH, 20,
				HHITText.translatable("hhitmod.settings.blacklist.add"), button -> {
					saved(HHITModClient.settings().addToBlacklist(HHITModClient.entryOf(heldItem()))
							!= HHITSettings.Change.SAVE_FAILED);
					list.refresh();
				}, (button, poseStack, mouseX, mouseY) -> showTooltip(poseStack, addTooltip, mouseX, mouseY)));
		addRenderableWidget(new Button(left + COLUMN_WIDTH + GAP, footerY, COLUMN_WIDTH, 20,
				HHITText.translatable("gui.done"), button -> onClose()));
		updateAddButton();
	}

	private Button.OnTooltip tooltip(String key) {
		return (button, poseStack, mouseX, mouseY) -> showTooltip(poseStack, key, mouseX, mouseY);
	}

	private void showTooltip(PoseStack poseStack, String key, int mouseX, int mouseY) {
		renderTooltip(poseStack, this.font.split(HHITText.translatable(key), 170), mouseX, mouseY);
	}

	/** Records whether the last change was saved, so a failure is shown instead of being lost on restart. */
	private void saved(boolean saved) {
		saveError = saved ? null : HHITText.translatable(HHITSettings.SAVE_FAILED_KEY).withStyle(ChatFormatting.RED);
	}

	/** "Add held item" works only with an item in hand that is not in the list yet. */
	private void updateAddButton() {
		ItemStack held = heldItem();
		String reason = held.isEmpty() ? "hhitmod.settings.blacklist.add.empty"
				: HHITModClient.settings().blacklist().contains(HHITModClient.entryOf(held))
						? "hhitmod.settings.blacklist.add.already"
				: null;
		addButton.active = reason == null;
		addTooltip = reason == null ? "hhitmod.settings.blacklist.add.tooltip" : reason;
	}

	/** Category and renamed-item buttons only matter while hiding is on, so they are greyed out otherwise. */
	private void updateCategoryButtons() {
		for (Button button : categoryButtons)
			button.active = HHITModClient.settings().isHidingEnabled();
	}

	private static Component categoryLabel(HideCategory category) {
		return CommonComponents.optionStatus(HHITText.translatable(category.translationKey()),
				HHITModClient.settings().isCategoryHidden(category));
	}

	private static Component renamedLabel() {
		return CommonComponents.optionStatus(HHITText.translatable("hhitmod.settings.renamed"),
				HHITModClient.settings().isShowRenamedItems());
	}

	private ItemStack heldItem() {
		return this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getMainHandItem();
	}

	private static Component hideLabel() {
		return CommonComponents.optionStatus(HHITText.translatable("hhitmod.settings.hide"),
				HHITModClient.settings().isHidingEnabled());
	}

	private Component hotkeyLabel() {
		Component key = HHITHotkey.key().getTranslatedKeyMessage();
		if (capturingHotkey)
			key = HHITText.literal("> ").append(key.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
					.append(" <").withStyle(ChatFormatting.YELLOW);
		return CommonComponents.optionNameValue(HHITText.translatable("hhitmod.settings.hotkey"), key);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (capturingHotkey) {
			// Escape cancels instead of unbinding, so the hotkey cannot be lost by accident.
			if (keyCode != InputConstants.KEY_ESCAPE) {
				HHITHotkey.key().setKey(InputConstants.getKey(keyCode, scanCode));
				KeyMapping.resetMapping();
				this.minecraft.options.save();
			}
			capturingHotkey = false;
			hotkeyButton.setMessage(hotkeyLabel());
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
		renderBackground(poseStack);
		drawCenteredString(poseStack, this.font, this.title, this.width / 2, 12, 0xFFFFFF);
		if (saveError != null)
			drawCenteredString(poseStack, this.font, saveError, this.width / 2, HEADER_HEIGHT - 10, 0xFFFFFF);
		drawString(poseStack, this.font, HHITText.translatable("hhitmod.settings.categories"), left, top + 24, 0xFFFFFF);
		drawString(poseStack, this.font, HHITText.translatable("hhitmod.settings.blacklist"), left, top + 112, 0xFFFFFF);
		if (list.children().isEmpty())
			drawCenteredString(poseStack, this.font, HHITText.translatable("hhitmod.settings.blacklist.empty"),
					this.width / 2, top + 136, 0xA0A0A0);
		super.render(poseStack, mouseX, mouseY, partialTick);
	}

	@Override
	public void onClose() {
		HHITModClient.openScreen(parent);
	}

	private class BlacklistList extends ContainerObjectSelectionList<BlacklistList.Row> {
		private final int listTop;
		private final int listBottom;

		BlacklistList(int listTop, int listBottom) {
			super(HHITOldSettingsScreen.this.minecraft, HHITOldSettingsScreen.this.width,
					HHITOldSettingsScreen.this.height, listTop, listBottom, 24);
			this.listTop = listTop;
			this.listBottom = listBottom;
			// Otherwise the list paints dirt over the buttons above and below it.
			setRenderBackground(false);
			setRenderTopAndBottom(false);
			refresh();
		}

		void refresh() {
			replaceEntries(HHITModClient.settings().blacklist().stream().map(Row::new).toList());
			setScrollAmount(getScrollAmount());
			if (addButton != null)
				updateAddButton();
		}

		@Override
		public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
			// Rows scrolled halfway out must not cover the buttons around the list.
			Window window = HHITOldSettingsScreen.this.minecraft.getWindow();
			double scale = window.getGuiScale();
			RenderSystem.enableScissor(0, (int) (window.getHeight() - listBottom * scale), window.getWidth(),
					(int) (Math.max(0, listBottom - listTop) * scale));
			super.render(poseStack, mouseX, mouseY, partialTick);
			RenderSystem.disableScissor();
		}

		@Override
		public int getRowWidth() {
			return ROW_WIDTH;
		}

		/** The default position is made for narrower rows and would cover the remove buttons. */
		@Override
		protected int getScrollbarPosition() {
			return getRowRight() + 6;
		}

		private class Row extends ContainerObjectSelectionList.Entry<Row> {
			private final ItemStack icon;
			private final Component label;
			private final Button removeButton;

			Row(HHITBlacklist.Entry entry) {
				Item item = HHITCompat.item(entry.itemId());
				icon = item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
				Component name = item == Items.AIR
						? HHITText.literal(entry.itemId())
						: HHITText.translatable(item.getDescriptionId());
				label = entry.customName() == null
						? name
						: HHITText.literal("").append(name)
								.append(HHITText.literal(" \"" + entry.customName() + "\"").withStyle(ChatFormatting.GRAY));
				removeButton = new Button(0, 0, 60, 20, HHITText.translatable("hhitmod.settings.blacklist.remove"), button -> {
					saved(HHITModClient.settings().removeFromBlacklist(entry) != HHITSettings.Change.SAVE_FAILED);
					refresh();
				});
				if (entry.customName() != null && !icon.isEmpty())
					HHITCompat.setCustomName(icon, entry.customName());
			}

			@Override
			public void render(PoseStack poseStack, int index, int rowTop, int rowLeft, int rowWidth, int rowHeight,
					int mouseX, int mouseY, boolean hovered, float partialTick) {
				int middle = rowTop + rowHeight / 2;
				HHITOldSettingsScreen.this.itemRenderer.renderAndDecorateItem(icon, rowLeft, middle - 8);
				drawString(poseStack, HHITOldSettingsScreen.this.font, label, rowLeft + 22, middle - 4, 0xFFFFFF);
				removeButton.x = rowLeft + rowWidth - 4 - removeButton.getWidth();
				removeButton.y = middle - 10;
				removeButton.render(poseStack, mouseX, mouseY, partialTick);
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
