package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITBlacklist;
import com.rickdomasco.hidehelditemtooltip.HHITSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.fml.client.GuiScrollingList;

/** The scrolling blacklist in the settings screen, with a remove button on every row. */
final class BlacklistList extends GuiScrollingList {
	/** Room for the scroll bar, so it does not cover the remove buttons. */
	private static final int SCROLL_BAR_SPACE = 12;
	private static final int ROW_HEIGHT = 24;
	private static final int REMOVE_WIDTH = 60;

	private final Minecraft minecraft = Minecraft.getMinecraft();
	private final HHITSettingsScreen screen;
	private final HHITSettings settings = HHITClient.settings();
	private final List<Row> rows = new ArrayList<>();
	/** The row whose remove button was clicked while the list was being drawn. */
	private Row clicked;

	BlacklistList(HHITSettingsScreen screen, int left, int top, int bottom) {
		super(Minecraft.getMinecraft(), HHITSettingsScreen.ROW_WIDTH + SCROLL_BAR_SPACE, bottom - top, top, bottom, left,
				ROW_HEIGHT, screen.width, screen.height);
		this.screen = screen;
		refresh();
	}

	void refresh() {
		rows.clear();
		for (HHITBlacklist.Entry entry : settings.blacklist())
			rows.add(new Row(entry));
	}

	private boolean isInside(int mouseY) {
		return mouseY >= top && mouseY < bottom;
	}

	@Override
	protected int getSize() {
		return rows.size();
	}

	/** Never less than the visible height, because shorter lists would be centered. */
	@Override
	protected int getContentHeight() {
		return Math.max(super.getContentHeight(), listHeight - 4);
	}

	/** The list takes the mouse clicks over it for itself, so the screen never sees them. */
	@Override
	protected void elementClicked(int index, boolean doubleClick) {
		Row row = rows.get(index);
		if (row.removeButton.mousePressed(minecraft, mouseX, mouseY))
			clicked = row;
	}

	@Override
	protected boolean isSelected(int index) {
		return false;
	}

	/** Called before the list is drawn, so the rows can still change. */
	@Override
	protected void drawBackground() {
		if (clicked == null)
			return;
		HHITBlacklist.Entry entry = clicked.entry;
		clicked.removeButton.playPressSound(minecraft.getSoundHandler());
		clicked = null;
		screen.changed(settings.removeFromBlacklist(entry));
	}

	/** Keeps the world visible behind the list, as behind the rest of the screen. */
	@Override
	protected void drawGradientRect(int left, int top, int right, int bottom, int color1, int color2) {
	}

	@Override
	protected void drawSlot(int index, int right, int rowTop, int height, Tessellator tessellator) {
		rows.get(index).draw(left, rowTop + height / 2);
	}

	private final class Row {
		private final HHITBlacklist.Entry entry;
		private final ItemStack icon;
		private final String label;
		private final GuiButton removeButton = new GuiButton(0, 0, 0, REMOVE_WIDTH, 20,
				I18n.format("hhitmod.settings.blacklist.remove"));

		Row(HHITBlacklist.Entry entry) {
			this.entry = entry;
			icon = MinecraftGame.stack(entry.itemId());
			String name = MinecraftGame.name(entry.itemId());
			label = entry.customName() == null ? name
					: name + EnumChatFormatting.RESET + EnumChatFormatting.GRAY + " \"" + entry.customName() + "\"";
		}

		void draw(int x, int middle) {
			FontRenderer font = minecraft.fontRendererObj;
			GlStateManager.enableDepth();
			RenderHelper.enableGUIStandardItemLighting();
			minecraft.getRenderItem().renderItemAndEffectIntoGUI(icon, x, middle - 8);
			RenderHelper.disableStandardItemLighting();
			GlStateManager.disableDepth();

			int removeLeft = x + HHITSettingsScreen.ROW_WIDTH - 4 - REMOVE_WIDTH;
			font.drawStringWithShadow(font.trimStringToWidth(label, removeLeft - x - 26), x + 22, middle - 4, 0xFFFFFF);
			removeButton.xPosition = removeLeft;
			removeButton.yPosition = middle - 10;
			removeButton.drawButton(minecraft, mouseX, isInside(mouseY) ? mouseY : -1);
		}
	}
}
