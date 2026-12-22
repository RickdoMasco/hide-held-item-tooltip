package com.rickdomasco.hidehelditemtooltip.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.rickdomasco.hidehelditemtooltip.HHITBlacklist;
import com.rickdomasco.hidehelditemtooltip.HHITSettings;
import com.rickdomasco.hidehelditemtooltip.HideCategory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.MainWindow;
import net.minecraft.client.gui.DialogTexts;
import net.minecraft.client.gui.IGuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.list.AbstractOptionList;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

/** The settings screen, laid out like the one of the modern versions. Every change is applied and saved at once. */
final class HHITSettingsScreen extends Screen {
	private static final int COLUMN_WIDTH = 150;
	private static final int GAP = 10;
	private static final int ROW_WIDTH = COLUMN_WIDTH * 2 + GAP;
	private static final int HEADER_HEIGHT = 33;
	private static final int FOOTER_HEIGHT = 33;

	private final HHITSettings settings = HHITClient.settings();
	private final Screen parent;
	private Button hotkeyButton;
	private Button addButton;
	private String addTooltip;
	/** Shown under the title after a save failed, until the next change saves. */
	private ITextComponent saveError;
	private final List<Button> categoryButtons = new ArrayList<>();
	private BlacklistList blacklist;
	private int left;
	private int top;
	private boolean capturingHotkey;

	/** @param parent the screen to return to, or {@code null} to return to the game */
	HHITSettingsScreen(Screen parent) {
		super(new TranslationTextComponent("hhitmod.settings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		left = (this.width - ROW_WIDTH) / 2;
		top = HEADER_HEIGHT + 4;

		addButton(new Button(left, top, COLUMN_WIDTH, 20, hideLabel(), button -> {
			saved(settings.setHidingEnabled(!settings.isHidingEnabled()));
			button.setMessage(hideLabel());
			updateCategoryButtons();
		}));

		hotkeyButton = addButton(new Button(left + COLUMN_WIDTH + GAP, top, COLUMN_WIDTH, 20, hotkeyLabel(), button -> {
			capturingHotkey = true;
			button.setMessage(hotkeyLabel());
		}, tooltip("hhitmod.settings.hotkey.tooltip")));

		categoryButtons.clear();
		int categoryWidth = (ROW_WIDTH - 2 * GAP) / 3;
		for (HideCategory category : HideCategory.values()) {
			int column = category.ordinal() % 3;
			int row = category.ordinal() / 3;
			categoryButtons.add(addButton(new Button(left + column * (categoryWidth + GAP), top + 36 + row * 24,
					categoryWidth, 20, categoryLabel(category), button -> {
						saved(settings.setCategoryHidden(category, !settings.isCategoryHidden(category)));
						button.setMessage(categoryLabel(category));
					})));
		}
		categoryButtons.add(addButton(new Button(left, top + 84, ROW_WIDTH, 20, renamedLabel(), button -> {
			saved(settings.setShowRenamedItems(!settings.isShowRenamedItems()));
			button.setMessage(renamedLabel());
		}, tooltip("hhitmod.settings.renamed.tooltip"))));
		updateCategoryButtons();

		blacklist = addWidget(new BlacklistList(top + 124, this.height - FOOTER_HEIGHT));

		int footerY = this.height - FOOTER_HEIGHT + 7;
		addButton = addButton(new Button(left, footerY, COLUMN_WIDTH, 20,
				new TranslationTextComponent("hhitmod.settings.blacklist.add"), button -> {
					saved(settings.addToBlacklist(heldEntry()) != HHITSettings.Change.SAVE_FAILED);
					blacklist.refresh();
				}, (button, matrixStack, mouseX, mouseY) -> showTooltip(matrixStack, addTooltip, mouseX, mouseY)));
		addButton(new Button(left + COLUMN_WIDTH + GAP, footerY, COLUMN_WIDTH, 20, DialogTexts.GUI_DONE,
				button -> onClose()));
		updateAddButton();
	}

	private Button.ITooltip tooltip(String key) {
		return (button, matrixStack, mouseX, mouseY) -> showTooltip(matrixStack, key, mouseX, mouseY);
	}

	private void showTooltip(MatrixStack matrixStack, String key, int mouseX, int mouseY) {
		renderTooltip(matrixStack, this.font.split(new TranslationTextComponent(key), 170), mouseX, mouseY);
	}

	/** Records whether the last change was saved, so a failure is shown instead of being lost on restart. */
	private void saved(boolean saved) {
		saveError = saved ? null
				: new TranslationTextComponent("hhitmod.chat.save_failed").withStyle(TextFormatting.RED);
	}

	/** "Add held item" works only with an item in hand that is not in the list yet. */
	private void updateAddButton() {
		String reason = HHITForgeGame.heldStack().isEmpty() ? "hhitmod.settings.blacklist.add.empty"
				: settings.blacklist().contains(heldEntry()) ? "hhitmod.settings.blacklist.add.already"
				: null;
		addButton.active = reason == null;
		addTooltip = reason == null ? "hhitmod.settings.blacklist.add.tooltip" : reason;
	}

	private static HHITBlacklist.Entry heldEntry() {
		return HHITForgeGame.describe(HHITForgeGame.heldStack()).toEntry();
	}

	/** Category and renamed-item buttons only matter while hiding is on, so they are greyed out otherwise. */
	private void updateCategoryButtons() {
		for (Button button : categoryButtons)
			button.active = settings.isHidingEnabled();
	}

	private ITextComponent hideLabel() {
		return DialogTexts.optionStatus(new TranslationTextComponent("hhitmod.settings.hide"),
				settings.isHidingEnabled());
	}

	private ITextComponent categoryLabel(HideCategory category) {
		return DialogTexts.optionStatus(new TranslationTextComponent(category.translationKey()),
				settings.isCategoryHidden(category));
	}

	private ITextComponent renamedLabel() {
		return DialogTexts.optionStatus(new TranslationTextComponent("hhitmod.settings.renamed"),
				settings.isShowRenamedItems());
	}

	private ITextComponent hotkeyLabel() {
		ITextComponent key = HHITClient.toggleKey().getTranslatedKeyMessage();
		if (capturingHotkey)
			key = new StringTextComponent("> ")
					.append(key.copy().withStyle(TextFormatting.WHITE, TextFormatting.UNDERLINE))
					.append(" <").withStyle(TextFormatting.YELLOW);
		return new TranslationTextComponent("options.generic_value",
				new TranslationTextComponent("hhitmod.settings.hotkey"), key);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (capturingHotkey) {
			// Escape cancels instead of unbinding, so the hotkey cannot be lost by accident.
			if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
				// Also clears a modifier such as Ctrl that was set in Controls.
				HHITClient.toggleKey().setKeyModifierAndCode(KeyModifier.NONE, InputMappings.getKey(keyCode, scanCode));
				KeyBinding.resetMapping();
				this.minecraft.options.save();
			}
			capturingHotkey = false;
			hotkeyButton.setMessage(hotkeyLabel());
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTick) {
		renderBackground(matrixStack);
		drawCenteredString(matrixStack, this.font, this.title, this.width / 2, 12, 0xFFFFFF);
		if (saveError != null)
			drawCenteredString(matrixStack, this.font, saveError, this.width / 2, HEADER_HEIGHT - 10, 0xFFFFFF);
		drawString(matrixStack, this.font, new TranslationTextComponent("hhitmod.settings.categories"), left, top + 24,
				0xFFFFFF);
		drawString(matrixStack, this.font, new TranslationTextComponent("hhitmod.settings.blacklist"), left, top + 112,
				0xFFFFFF);
		if (blacklist.children().isEmpty())
			drawCenteredString(matrixStack, this.font, new TranslationTextComponent("hhitmod.settings.blacklist.empty"),
					this.width / 2, top + 136, 0xA0A0A0);
		// Before the buttons, so their tooltips are drawn over it.
		blacklist.render(matrixStack, mouseX, mouseY, partialTick);
		super.render(matrixStack, mouseX, mouseY, partialTick);
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(parent);
	}

	private final class BlacklistList extends AbstractOptionList<Row> {
		BlacklistList(int listTop, int listBottom) {
			super(HHITSettingsScreen.this.minecraft, HHITSettingsScreen.this.width, HHITSettingsScreen.this.height,
					listTop, listBottom, 24);
			// Otherwise the list paints dirt over the buttons above and below it.
			setRenderBackground(false);
			setRenderTopAndBottom(false);
			refresh();
		}

		void refresh() {
			replaceEntries(settings.blacklist().stream().map(Row::new).collect(Collectors.toList()));
			setScrollAmount(getScrollAmount());
			if (addButton != null)
				updateAddButton();
		}

		@Override
		public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTick) {
			// Rows scrolled halfway out must not cover the buttons around the list.
			MainWindow window = this.minecraft.getWindow();
			double scale = window.getGuiScale();
			RenderSystem.enableScissor(0, (int) (window.getHeight() - getBottom() * scale), window.getWidth(),
					(int) (Math.max(0, getBottom() - getTop()) * scale));
			super.render(matrixStack, mouseX, mouseY, partialTick);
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
	}

	private final class Row extends AbstractOptionList.Entry<Row> {
		private final ItemStack icon;
		private final ITextComponent label;
		private final Button removeButton;

		Row(HHITBlacklist.Entry entry) {
			Item item = HHITForgeGame.item(entry.itemId());
			icon = item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
			ITextComponent name = item == Items.AIR ? new StringTextComponent(entry.itemId()) : item.getName(icon);
			label = entry.customName() == null
					? name
					: new StringTextComponent("").append(name).append(new StringTextComponent(
							" \"" + entry.customName() + "\"").withStyle(TextFormatting.GRAY));
			removeButton = new Button(0, 0, 60, 20, new TranslationTextComponent("hhitmod.settings.blacklist.remove"),
					button -> {
						saved(settings.removeFromBlacklist(entry) != HHITSettings.Change.SAVE_FAILED);
						blacklist.refresh();
					});
		}

		@Override
		public void render(MatrixStack matrixStack, int index, int rowTop, int rowLeft, int rowWidth, int rowHeight,
				int mouseX, int mouseY, boolean hovered, float partialTick) {
			int middle = rowTop + rowHeight / 2;
			HHITSettingsScreen.this.itemRenderer.renderAndDecorateItem(icon, rowLeft, middle - 8);
			drawString(matrixStack, HHITSettingsScreen.this.font, label, rowLeft + 22, middle - 4, 0xFFFFFF);
			removeButton.x = rowLeft + rowWidth - 4 - removeButton.getWidth();
			removeButton.y = middle - 10;
			removeButton.render(matrixStack, mouseX, mouseY, partialTick);
		}

		@Override
		public List<? extends IGuiEventListener> children() {
			return Collections.singletonList(removeButton);
		}
	}
}
