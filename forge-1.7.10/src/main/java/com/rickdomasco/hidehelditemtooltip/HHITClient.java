package com.rickdomasco.hidehelditemtooltip;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.ClientCommandHandler;
import org.lwjgl.input.Keyboard;

/** Everything both 1.7.10 jars do on the client, except hiding the popup itself. */
public final class HHITClient {
	private static final KeyBinding TOGGLE_KEY = new KeyBinding("key.hhitmod.toggle", Keyboard.KEY_H,
			"key.category.hhitmod.hotkeys");

	private static HHITSettings settings;
	private static HHITCommand command;
	private static boolean openSettings;

	private HHITClient() {
	}

	static void init(Path configDirectory) {
		settings = HHITSettings.load(configDirectory);
		command = new HHITCommand(settings, new ClientGame());
		ClientRegistry.registerKeyBinding(TOGGLE_KEY);
		ClientCommandHandler.instance.registerCommand(new ClientCommand(command));
		FMLCommonHandler.instance().bus().register(new TickHandler());
	}

	/** Whether the popup with the name of this stack must not be drawn. */
	public static boolean hidesName(ItemStack stack) {
		if (!settings.isHidingEnabled())
			return false;
		HeldItem item = Items1710.describe(stack);
		return item != null && settings.shouldHide(item);
	}

	static HHITSettings settings() {
		return settings;
	}

	static KeyBinding toggleKey() {
		return TOGGLE_KEY;
	}

	/** Opens the settings with the next tick, because the chat screen closes itself after running a command. */
	static void openSettingsSoon() {
		openSettings = true;
	}

	public static final class TickHandler {
		@SubscribeEvent
		public void onClientTick(TickEvent.ClientTickEvent event) {
			if (event.phase != TickEvent.Phase.END)
				return;
			while (TOGGLE_KEY.isPressed()) {
				// In this version the game also reports the H of F3 + H, its own shortcut for advanced tooltips.
				if (!Keyboard.isKeyDown(Keyboard.KEY_F3))
					command.setEnabled(!settings.isHidingEnabled());
			}
			if (openSettings) {
				openSettings = false;
				Minecraft.getMinecraft().displayGuiScreen(new HHITSettingsScreen(null));
			}
		}
	}
}
