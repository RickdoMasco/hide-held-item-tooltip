package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITSettings;
import com.rickdomasco.hidehelditemtooltip.HideCategory;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** The settings, laid out like the screen of the versions for newer Minecraft. */
public final class HHITSettingsScreen extends GuiScreen {
	private static final int COLUMN_WIDTH = 150;
	private static final int GAP = 10;
	static final int ROW_WIDTH = COLUMN_WIDTH * 2 + GAP;
	private static final int HEADER_HEIGHT = 33;
	private static final int FOOTER_HEIGHT = 33;
	private static final int TOOLTIP_WIDTH = 170;

	private static final int HIDE_BUTTON = 0;
	private static final int HOTKEY_BUTTON = 1;
	private static final int RENAMED_BUTTON = 2;
	private static final int ADD_BUTTON = 3;
	private static final int DONE_BUTTON = 4;
	/** The first of one button per category, in their order. */
	private static final int CATEGORY_BUTTONS = 10;

	private final GuiScreen parent;
	private final HHITSettings settings = HHITClient.settings();
	private final List<GuiButton> categoryButtons = new ArrayList<>();
	private GuiButton hideButton;
	private GuiButton hotkeyButton;
	private GuiButton renamedButton;
	private GuiButton addHeldButton;
	private String addTooltip;
	/** Shown under the title after a save failed, until the next change saves. */
	private boolean saveFailed;
	private BlacklistList list;
	private int left;
	private int top;
	private boolean capturingHotkey;

	/** @param parent the screen to return to, or {@code null} to return to the game */
	public HHITSettingsScreen(GuiScreen parent) {
		this.parent = parent;
	}

	@Override
	public void initGui() {
		left = (width - ROW_WIDTH) / 2;
		top = HEADER_HEIGHT + 4;
		int footerTop = height - FOOTER_HEIGHT;

		hideButton = addButton(new GuiButton(HIDE_BUTTON, left, top, COLUMN_WIDTH, 20, ""));
		hotkeyButton = addButton(new GuiButton(HOTKEY_BUTTON, left + COLUMN_WIDTH + GAP, top, COLUMN_WIDTH, 20, ""));

		categoryButtons.clear();
		int categoryWidth = (ROW_WIDTH - 2 * GAP) / 3;
		for (HideCategory category : HideCategory.values()) {
			int column = category.ordinal() % 3;
			int row = category.ordinal() / 3;
			categoryButtons.add(addButton(new GuiButton(CATEGORY_BUTTONS + category.ordinal(),
					left + column * (categoryWidth + GAP), top + 36 + row * 24, categoryWidth, 20, "")));
		}
		renamedButton = addButton(new GuiButton(RENAMED_BUTTON, left, top + 84, ROW_WIDTH, 20, ""));

		addHeldButton = addButton(new GuiButton(ADD_BUTTON, left, footerTop + 7, COLUMN_WIDTH, 20,
				I18n.format("hhitmod.settings.blacklist.add")));
		addButton(new GuiButton(DONE_BUTTON, left + COLUMN_WIDTH + GAP, footerTop + 7, COLUMN_WIDTH, 20,
				I18n.format("gui.done")));

		list = new BlacklistList(this, left, top + 124, footerTop);
		refresh();
	}

	/** Updates every button to the current settings. */
	private void refresh() {
		hideButton.displayString = onOff("hhitmod.settings.hide", settings.isHidingEnabled());
		hotkeyButton.displayString = I18n.format("hhitmod.settings.hotkey") + ": " + hotkeyName();
		renamedButton.displayString = onOff("hhitmod.settings.renamed", settings.isShowRenamedItems());
		// These only matter while hiding is on, so they are greyed out otherwise.
		renamedButton.enabled = settings.isHidingEnabled();
		for (HideCategory category : HideCategory.values()) {
			GuiButton button = categoryButtons.get(category.ordinal());
			button.displayString = onOff(category.translationKey(), settings.isCategoryHidden(category));
			button.enabled = settings.isHidingEnabled();
		}

		ItemStack held = HeldItems.stack();
		String reason = held.isEmpty() ? "hhitmod.settings.blacklist.add.empty"
				: settings.blacklist().contains(HeldItems.describe(held).toEntry()) ? "hhitmod.settings.blacklist.add.already"
				: null;
		addHeldButton.enabled = reason == null;
		addTooltip = reason == null ? "hhitmod.settings.blacklist.add.tooltip" : reason;
	}

	private static String onOff(String key, boolean on) {
		return I18n.format(key) + ": " + I18n.format(on ? "options.on" : "options.off");
	}

	private String hotkeyName() {
		String key = HHITClient.toggleKey().getDisplayName();
		return capturingHotkey
				? TextFormatting.YELLOW + "> " + TextFormatting.WHITE + TextFormatting.UNDERLINE + key
						+ TextFormatting.YELLOW + " <"
				: key;
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		switch (button.id) {
			case HIDE_BUTTON:
				saveFailed = !settings.setHidingEnabled(!settings.isHidingEnabled());
				break;
			case HOTKEY_BUTTON:
				capturingHotkey = true;
				break;
			case RENAMED_BUTTON:
				saveFailed = !settings.setShowRenamedItems(!settings.isShowRenamedItems());
				break;
			case ADD_BUTTON:
				changed(settings.addToBlacklist(HeldItems.describe(HeldItems.stack()).toEntry()));
				break;
			case DONE_BUTTON:
				close();
				return;
			default:
				HideCategory category = HideCategory.values()[button.id - CATEGORY_BUTTONS];
				saveFailed = !settings.setCategoryHidden(category, !settings.isCategoryHidden(category));
		}
		refresh();
	}

	/** Called after the blacklist was edited. */
	void changed(HHITSettings.Change change) {
		saveFailed = change == HHITSettings.Change.SAVE_FAILED;
		list.refresh();
		refresh();
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) throws IOException {
		if (capturingHotkey) {
			// Escape cancels instead of unbinding, so the hotkey cannot be lost by accident.
			if (keyCode != Keyboard.KEY_ESCAPE)
				setHotkey(keyCode == 0 ? typedChar + 256 : keyCode);
			capturingHotkey = false;
			refresh();
		} else if (keyCode == Keyboard.KEY_ESCAPE) {
			close();
		}
	}

	private void setHotkey(int keyCode) {
		HHITClient.toggleKey().setKeyModifierAndCode(KeyModifier.NONE, keyCode);
		KeyBinding.resetKeyBindingArrayAndHash();
		mc.gameSettings.saveOptions();
	}

	@Override
	public void handleMouseInput() throws IOException {
		super.handleMouseInput();
		int mouseX = Mouse.getEventX() * width / mc.displayWidth;
		int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
		list.handleMouseInput(mouseX, mouseY);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (mouseButton == 0 && mc.currentScreen == this)
			list.mouseClicked(mouseX, mouseY);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		list.drawScreen(mouseX, mouseY, partialTicks);
		drawCenteredString(fontRenderer, I18n.format("hhitmod.settings.title"), width / 2, 12, 0xFFFFFF);
		if (saveFailed)
			drawCenteredString(fontRenderer, TextFormatting.RED + I18n.format("hhitmod.chat.save_failed"), width / 2,
					HEADER_HEIGHT - 10, 0xFFFFFF);
		drawString(fontRenderer, I18n.format("hhitmod.settings.categories"), left, top + 24, 0xFFFFFF);
		drawString(fontRenderer, I18n.format("hhitmod.settings.blacklist"), left, top + 112, 0xFFFFFF);
		if (settings.blacklist().isEmpty())
			drawCenteredString(fontRenderer, I18n.format("hhitmod.settings.blacklist.empty"), width / 2, top + 136,
					0xA0A0A0);
		super.drawScreen(mouseX, mouseY, partialTicks);

		if (hotkeyButton.isMouseOver())
			drawTooltip("hhitmod.settings.hotkey.tooltip", mouseX, mouseY);
		else if (renamedButton.isMouseOver())
			drawTooltip("hhitmod.settings.renamed.tooltip", mouseX, mouseY);
		else if (addHeldButton.isMouseOver())
			drawTooltip(addTooltip, mouseX, mouseY);
	}

	private void drawTooltip(String key, int mouseX, int mouseY) {
		drawHoveringText(fontRenderer.listFormattedStringToWidth(I18n.format(key), TOOLTIP_WIDTH), mouseX, mouseY);
	}

	private void close() {
		mc.displayGuiScreen(parent);
	}
}
