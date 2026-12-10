package com.rickdomasco.hidehelditemtooltip.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A small settings screen, opened with {@code /hhit settings} or from Mod Menu. */
public class HHITSettingsScreen extends Screen {
	private static final int BUTTON_WIDTH = 200;

	private final Screen parent;
	private Button hideButton;

	/** @param parent the screen to return to, or {@code null} to return to the game */
	public HHITSettingsScreen(Screen parent) {
		super(Component.translatable("hhitmod.settings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int x = (this.width - BUTTON_WIDTH) / 2;
		int y = this.height / 2 - 24;

		hideButton = addRenderableWidget(Button.builder(hideButtonLabel(), button -> {
			HHITModClient.setHideHeldItemTooltipEnabled(!HHITModClient.isHideHeldItemTooltipEnabled());
			button.setMessage(hideButtonLabel());
		}).bounds(x, y, BUTTON_WIDTH, 20).build());

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
				.bounds(x, y + 32, BUTTON_WIDTH, 20)
				.build());
	}

	private static Component hideButtonLabel() {
		return Component.translatable(HHITModClient.isHideHeldItemTooltipEnabled()
				? "hhitmod.settings.hide.on"
				: "hhitmod.settings.hide.off");
	}

	@Override
	public void onClose() {
		HHITModClient.openScreen(parent);
	}
}
