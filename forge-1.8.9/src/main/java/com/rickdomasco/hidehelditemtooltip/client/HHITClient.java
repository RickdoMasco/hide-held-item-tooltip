package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITCommand;
import com.rickdomasco.hidehelditemtooltip.HHITSettings;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/** Connects the shared settings and command to the game. */
public final class HHITClient {
	private static final KeyBinding TOGGLE_KEY = new KeyBinding("key.hhitmod.toggle", Keyboard.KEY_H,
			"key.category.hhitmod.hotkeys");

	private static HHITSettings settings;
	private static HHITCommand command;
	private static boolean openSettings;

	private HHITClient() {
	}

	public static void load(Path configDirectory) {
		settings = HHITSettings.load(configDirectory);
		command = new HHITCommand(settings, new MinecraftGame());
	}

	public static void register() {
		ClientRegistry.registerKeyBinding(TOGGLE_KEY);
		ClientCommandHandler.instance.registerCommand(new ChatCommand(command));
		MinecraftForge.EVENT_BUS.register(new TickHandler());
		MinecraftForge.EVENT_BUS.register(new NamePopupHider(settings));
	}

	static HHITSettings settings() {
		return settings;
	}

	static KeyBinding toggleKey() {
		return TOGGLE_KEY;
	}

	/** The chat screen closes itself after running a command, so the settings screen has to wait for the next tick. */
	static void openSettingsNextTick() {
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
