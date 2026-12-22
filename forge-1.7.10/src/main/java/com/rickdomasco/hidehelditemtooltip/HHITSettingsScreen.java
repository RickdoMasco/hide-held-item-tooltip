package com.rickdomasco.hidehelditemtooltip;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** The settings screen, with the same layout as in the versions for newer Minecraft. */
public final class HHITSettingsScreen extends GuiScreen {
	private static final int COLUMN_WIDTH = 150;
	private static final int GAP = 10;
	private static final int ROW_WIDTH = COLUMN_WIDTH * 2 + GAP;
	private static final int HEADER_HEIGHT = 33;
	private static final int FOOTER_HEIGHT = 33;
	private static final int LIST_ROW_HEIGHT = 24;
	private static final int SCROLLBAR_WIDTH = 6;
	private static final int WHITE = 0xFFFFFF;
	private static final int GRAY = 0xA0A0A0;

	private static final int HIDE = 0;
	private static final int HOTKEY = 1;
	private static final int RENAMED = 2;
	private static final int ADD = 3;
	private static final int DONE = 4;
	/** Plus the category's position. */
	private static final int CATEGORY = 10;

	private final GuiScreen parent;
	private final HHITSettings settings = HHITClient.settings();
	private final List<GuiButton> categoryButtons = new ArrayList<>();
	private final List<Row> rows = new ArrayList<>();
	private GuiButton hideButton;
	private GuiButton hotkeyButton;
	private GuiButton renamedButton;
	private GuiButton addButton;
	private int left;
	private int top;
	private int listTop;
	private int listBottom;
	private int scroll;
	private boolean draggingScrollbar;
	private boolean capturingHotkey;
	/** Set after a save failed, until the next change saves. */
	private boolean saveFailed;

	/** @param parent the screen to return to, or {@code null} to return to the game. Forge's mod list needs this constructor. */
	public HHITSettingsScreen(GuiScreen parent) {
		this.parent = parent;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		left = (width - ROW_WIDTH) / 2;
		top = HEADER_HEIGHT + 4;
		listTop = top + 124;
		listBottom = height - FOOTER_HEIGHT;

		buttonList.clear();
		categoryButtons.clear();
		hideButton = button(HIDE, left, top, COLUMN_WIDTH);
		hotkeyButton = button(HOTKEY, left + COLUMN_WIDTH + GAP, top, COLUMN_WIDTH);
		int categoryWidth = (ROW_WIDTH - 2 * GAP) / 3;
		for (HideCategory category : HideCategory.values()) {
			int column = category.ordinal() % 3;
			int row = category.ordinal() / 3;
			categoryButtons.add(button(CATEGORY + category.ordinal(), left + column * (categoryWidth + GAP),
					top + 36 + row * 24, categoryWidth));
		}
		renamedButton = button(RENAMED, left, top + 84, ROW_WIDTH);
		int footerY = height - FOOTER_HEIGHT + 7;
		addButton = button(ADD, left, footerY, COLUMN_WIDTH);
		addButton.displayString = I18n.format("hhitmod.settings.blacklist.add");
		button(DONE, left + COLUMN_WIDTH + GAP, footerY, COLUMN_WIDTH).displayString = I18n.format("gui.done");

		updateButtons();
		updateRows();
	}

	@SuppressWarnings("unchecked")
	private GuiButton button(int id, int x, int y, int buttonWidth) {
		GuiButton button = new GuiButton(id, x, y, buttonWidth, 20, "");
		buttonList.add(button);
		return button;
	}

	private void updateButtons() {
		boolean hiding = settings.isHidingEnabled();
		hideButton.displayString = onOff("hhitmod.settings.hide", hiding);
		hotkeyButton.displayString = I18n.format("hhitmod.settings.hotkey") + ": " + hotkeyName();
		renamedButton.displayString = onOff("hhitmod.settings.renamed", settings.isShowRenamedItems());
		// These only matter while hiding is on.
		renamedButton.enabled = hiding;
		for (HideCategory category : HideCategory.values()) {
			GuiButton button = categoryButtons.get(category.ordinal());
			button.displayString = onOff(category.translationKey(), settings.isCategoryHidden(category));
			button.enabled = hiding;
		}
		addButton.enabled = addBlockedBecause() == null;
	}

	private static String onOff(String key, boolean on) {
		return I18n.format(key) + ": " + I18n.format(on ? "options.on" : "options.off");
	}

	private String hotkeyName() {
		String key = GameSettings.getKeyDisplayString(HHITClient.toggleKey().getKeyCode());
		return capturingHotkey
				? EnumChatFormatting.YELLOW + "> " + EnumChatFormatting.WHITE + EnumChatFormatting.UNDERLINE + key
						+ EnumChatFormatting.YELLOW + " <"
				: key;
	}

	/** The language key of the reason why the held item cannot be added, or {@code null} if it can. */
	private String addBlockedBecause() {
		HeldItem held = Items1710.describe(Items1710.heldStack());
		if (held == null)
			return "hhitmod.settings.blacklist.add.empty";
		return settings.blacklist().contains(held.toEntry()) ? "hhitmod.settings.blacklist.add.already" : null;
	}

	private void updateRows() {
		rows.clear();
		for (HHITBlacklist.Entry entry : settings.blacklist())
			rows.add(new Row(entry));
		scrollTo(scroll);
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		switch (button.id) {
			case HIDE:
				saveFailed = !settings.setHidingEnabled(!settings.isHidingEnabled());
				break;
			case HOTKEY:
				capturingHotkey = true;
				break;
			case RENAMED:
				saveFailed = !settings.setShowRenamedItems(!settings.isShowRenamedItems());
				break;
			case ADD:
				HeldItem held = Items1710.describe(Items1710.heldStack());
				if (held != null)
					saveFailed = settings.addToBlacklist(held.toEntry()) == HHITSettings.Change.SAVE_FAILED;
				updateRows();
				break;
			case DONE:
				close();
				return;
			default:
				HideCategory category = HideCategory.values()[button.id - CATEGORY];
				saveFailed = !settings.setCategoryHidden(category, !settings.isCategoryHidden(category));
		}
		updateButtons();
	}

	private void close() {
		mc.displayGuiScreen(parent);
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (capturingHotkey) {
			// Escape cancels instead of unbinding, so the hotkey cannot be lost by accident.
			if (key != Keyboard.KEY_ESCAPE && key != Keyboard.KEY_NONE) {
				mc.gameSettings.setOptionKeyBinding(HHITClient.toggleKey(), key);
				KeyBinding.resetKeyBindingArrayAndHash();
			}
			capturingHotkey = false;
			updateButtons();
		} else if (key == Keyboard.KEY_ESCAPE) {
			close();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		if (mouseButton != 0 || !isOverList(mouseY))
			return;
		if (maxScroll() > 0 && mouseX >= scrollbarX() && mouseX < scrollbarX() + SCROLLBAR_WIDTH) {
			draggingScrollbar = true;
			return;
		}
		for (Row row : rows) {
			if (row.removeButton.mousePressed(mc, mouseX, mouseY)) {
				row.removeButton.func_146113_a(mc.getSoundHandler());
				saveFailed = settings.removeFromBlacklist(row.entry) == HHITSettings.Change.SAVE_FAILED;
				updateRows();
				updateButtons();
				return;
			}
		}
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int mouseButton, long time) {
		if (draggingScrollbar) {
			int track = listBottom - listTop - scrollbarHeight();
			scrollTo((mouseY - listTop - scrollbarHeight() / 2) * maxScroll() / Math.max(1, track));
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int mouseButton) {
		super.mouseMovedOrUp(mouseX, mouseY, mouseButton);
		if (mouseButton == 0)
			draggingScrollbar = false;
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		scrollTo(scroll - Integer.signum(Mouse.getEventDWheel()) * LIST_ROW_HEIGHT / 2);
	}

	private boolean isOverList(int mouseY) {
		return mouseY >= listTop && mouseY < listBottom;
	}

	private int maxScroll() {
		return Math.max(0, rows.size() * LIST_ROW_HEIGHT - (listBottom - listTop));
	}

	private void scrollTo(int position) {
		scroll = Math.max(0, Math.min(position, maxScroll()));
		for (int i = 0; i < rows.size(); i++)
			rows.get(i).moveTo(listTop + i * LIST_ROW_HEIGHT - scroll);
	}

	private int scrollbarX() {
		return left + ROW_WIDTH + 6;
	}

	private int scrollbarHeight() {
		int visible = listBottom - listTop;
		return Math.max(8, visible * visible / Math.max(1, rows.size() * LIST_ROW_HEIGHT));
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRendererObj, I18n.format("hhitmod.settings.title"), width / 2, 12, WHITE);
		if (saveFailed)
			drawCenteredString(fontRendererObj, EnumChatFormatting.RED + I18n.format("hhitmod.chat.save_failed"),
					width / 2, HEADER_HEIGHT - 10, WHITE);
		drawString(fontRendererObj, I18n.format("hhitmod.settings.categories"), left, top + 24, WHITE);
		drawString(fontRendererObj, I18n.format("hhitmod.settings.blacklist"), left, top + 112, WHITE);
		drawList(mouseX, mouseY);
		super.drawScreen(mouseX, mouseY, partialTicks);
		drawTooltip(mouseX, mouseY);
	}

	private void drawList(int mouseX, int mouseY) {
		if (rows.isEmpty()) {
			drawCenteredString(fontRendererObj, I18n.format("hhitmod.settings.blacklist.empty"), width / 2, top + 136, GRAY);
			return;
		}
		// Rows scrolled halfway out must not cover the buttons around the list.
		int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor(0, mc.displayHeight - listBottom * scale, mc.displayWidth,
				Math.max(0, listBottom - listTop) * scale);
		for (Row row : rows)
			row.draw(mouseX, isOverList(mouseY) ? mouseY : -1);
		GL11.glDisable(GL11.GL_SCISSOR_TEST);

		if (maxScroll() > 0) {
			int x = scrollbarX();
			int barTop = listTop + scroll * (listBottom - listTop - scrollbarHeight()) / maxScroll();
			drawRect(x, listTop, x + SCROLLBAR_WIDTH, listBottom, 0xFF000000);
			drawRect(x, barTop, x + SCROLLBAR_WIDTH, barTop + scrollbarHeight(), 0xFFC0C0C0);
		}
	}

	private void drawTooltip(int mouseX, int mouseY) {
		String key = null;
		if (isOver(hotkeyButton, mouseX, mouseY))
			key = "hhitmod.settings.hotkey.tooltip";
		else if (isOver(renamedButton, mouseX, mouseY))
			key = "hhitmod.settings.renamed.tooltip";
		else if (isOver(addButton, mouseX, mouseY))
			key = addButton.enabled ? "hhitmod.settings.blacklist.add.tooltip" : addBlockedBecause();
		if (key != null)
			func_146283_a(fontRendererObj.listFormattedStringToWidth(I18n.format(key), 170), mouseX, mouseY);
	}

	private static boolean isOver(GuiButton button, int mouseX, int mouseY) {
		return mouseX >= button.xPosition && mouseX < button.xPosition + button.width && mouseY >= button.yPosition
				&& mouseY < button.yPosition + button.height;
	}

	private final class Row {
		private final HHITBlacklist.Entry entry;
		private final ItemStack icon;
		private final String label;
		private final GuiButton removeButton;

		Row(HHITBlacklist.Entry entry) {
			this.entry = entry;
			icon = Items1710.stack(entry.itemId());
			String name = icon == null ? entry.itemId() : icon.getDisplayName();
			label = entry.customName() == null
					? name
					: name + EnumChatFormatting.GRAY + " \"" + entry.customName() + EnumChatFormatting.GRAY + "\"";
			removeButton = new GuiButton(0, left + ROW_WIDTH - 64, 0, 60, 20,
					I18n.format("hhitmod.settings.blacklist.remove"));
		}

		void moveTo(int y) {
			removeButton.yPosition = y + 2;
		}

		void draw(int mouseX, int mouseY) {
			int middle = removeButton.yPosition + 10;
			if (middle < listTop - LIST_ROW_HEIGHT || middle > listBottom + LIST_ROW_HEIGHT)
				return;
			if (icon != null)
				drawIcon(middle - 8);
			drawString(fontRendererObj, label, left + 22, middle - 4, WHITE);
			removeButton.drawButton(mc, mouseX, mouseY);
		}

		private void drawIcon(int y) {
			RenderHelper.enableGUIStandardItemLighting();
			GL11.glEnable(GL12.GL_RESCALE_NORMAL);
			itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), icon, left, y);
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
			RenderHelper.disableStandardItemLighting();
		}
	}
}
