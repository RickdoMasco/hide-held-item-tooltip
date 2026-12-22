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
import net.minecraft.util.text.TextFormatting;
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

	void mouseClicked(int mouseX, int mouseY) {
		if (!isInside(mouseY))
			return;
		for (Row row : rows) {
			if (row.removeButton.mousePressed(minecraft, mouseX, mouseY)) {
				row.removeButton.playPressSound(minecraft.getSoundHandler());
				screen.changed(settings.removeFromBlacklist(row.entry));
				return;
			}
		}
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

	@Override
	protected void elementClicked(int index, boolean doubleClick) {
	}

	@Override
	protected boolean isSelected(int index) {
		return false;
	}

	/** Called before the rows are drawn. Rows that are scrolled out are not drawn, so they stay invisible. */
	@Override
	protected void drawBackground() {
		for (Row row : rows)
			row.removeButton.visible = false;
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
					: name + TextFormatting.RESET + TextFormatting.GRAY + " \"" + entry.customName() + "\"";
		}

		void draw(int x, int middle) {
			FontRenderer font = minecraft.fontRenderer;
			GlStateManager.enableDepth();
			RenderHelper.enableGUIStandardItemLighting();
			minecraft.getRenderItem().renderItemAndEffectIntoGUI(icon, x, middle - 8);
			RenderHelper.disableStandardItemLighting();
			GlStateManager.disableDepth();

			int removeLeft = x + HHITSettingsScreen.ROW_WIDTH - 4 - REMOVE_WIDTH;
			font.drawStringWithShadow(font.trimStringToWidth(label, removeLeft - x - 26), x + 22, middle - 4, 0xFFFFFF);
			removeButton.x = removeLeft;
			removeButton.y = middle - 10;
			removeButton.visible = true;
			removeButton.drawButton(minecraft, mouseX, isInside(mouseY) ? mouseY : -1, 0);
		}
	}
}
