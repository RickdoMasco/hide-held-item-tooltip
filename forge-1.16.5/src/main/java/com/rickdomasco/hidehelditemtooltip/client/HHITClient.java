package com.rickdomasco.hidehelditemtooltip.client;

import com.rickdomasco.hidehelditemtooltip.HHITCommand;
import com.rickdomasco.hidehelditemtooltip.HHITSettings;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;

/** Starts the mod on the client and connects the shared code to Forge's events. */
public final class HHITClient {
	private static final KeyBinding TOGGLE_KEY = new KeyBinding("key.hhitmod.toggle", GLFW.GLFW_KEY_H,
			"key.category.hhitmod.hotkeys");

	private static HHITSettings settings;
	private static HHITCommand command;
	private static boolean settingsScreenRequested;

	private HHITClient() {
	}

	/** Called once while the mod loads. */
	public static void start() {
		settings = HHITSettings.load(FMLPaths.CONFIGDIR.get());
		command = new HHITCommand(settings, new HHITForgeGame());

		ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.CONFIGGUIFACTORY,
				() -> (minecraft, parent) -> new HHITSettingsScreen(parent));
		FMLJavaModLoadingContext.get().getModEventBus().addListener(HHITClient::onClientSetup);
		MinecraftForge.EVENT_BUS.addListener(HHITClient::onClientTick);
		MinecraftForge.EVENT_BUS.addListener(HHITClient::onChatMessage);
		MinecraftForge.EVENT_BUS.addListener(HHITClient::onScreenOpening);
	}

	/** Whether the name popup should be hidden for the given held item. */
	public static boolean shouldHide(ItemStack stack) {
		// Asked every frame while the name is on screen, so skip the work when nothing is hidden.
		return settings.isHidingEnabled() && !stack.isEmpty() && settings.shouldHide(HHITForgeGame.describe(stack));
	}

	static HHITSettings settings() {
		return settings;
	}

	static KeyBinding toggleKey() {
		return TOGGLE_KEY;
	}

	/**
	 * Opens the settings screen on the next client tick. Opening it straight from a chat command does not
	 * work: the chat screen closes itself right after the command runs, taking the new screen with it.
	 */
	static void requestSettingsScreen() {
		settingsScreenRequested = true;
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> ClientRegistry.registerKeyBinding(TOGGLE_KEY));
	}

	private static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		if (settingsScreenRequested) {
			settingsScreenRequested = false;
			Minecraft.getInstance().setScreen(new HHITSettingsScreen(null));
		}
		if (TOGGLE_KEY.consumeClick())
			command.setEnabled(!settings.isHidingEnabled());
	}

	/** This Forge version has no client commands, so {@code /hhit} is taken out of the chat before it is sent. */
	private static void onChatMessage(ClientChatEvent event) {
		String message = event.getMessage();
		if (!message.equals("/hhit") && !message.startsWith("/hhit "))
			return;

		event.setCanceled(true);
		// The game does this only for messages that are sent.
		Minecraft.getInstance().gui.getChat().addRecentChat(message);
		command.run(message.substring("/hhit".length()).trim().toLowerCase(Locale.ROOT).split(" +"));
	}

	private static void onScreenOpening(GuiScreenEvent.InitGuiEvent.Pre event) {
		if (event.getGui() instanceof ChatScreen)
			HHITCommandCompletion.addTo(Minecraft.getInstance().getConnection(), command);
	}
}
