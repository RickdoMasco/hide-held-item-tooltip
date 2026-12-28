package com.rickdomasco.hidehelditemtooltip.client.platform;

import com.rickdomasco.hidehelditemtooltip.client.HHITModClient;
import com.rickdomasco.hidehelditemtooltip.client.command.HHITChatFeedback;
import com.rickdomasco.hidehelditemtooltip.client.command.HHITCommands;
import com.rickdomasco.hidehelditemtooltip.client.screen.HHITScreens;
//? if >=1.19 {
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//?} else {
/*import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.client.ConfigGuiHandler;
*///?}
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

/** Starts the mod on a Forge client. */
final class HHITForgeClient {
	private HHITForgeClient() {
	}

	static void start() {
		HHITModClient.start(FMLPaths.CONFIGDIR.get());
		//? if >=1.19 {
		FMLJavaModLoadingContext.get().getModEventBus().addListener(HHITForgeClient::registerKey);
		//?} else {
		/*ClientRegistry.registerKeyBinding(HHITModClient.toggleKey());
		*///?}
		MinecraftForge.EVENT_BUS.addListener(HHITForgeClient::registerCommands);
		MinecraftForge.EVENT_BUS.addListener(HHITForgeClient::tick);

		ModLoadingContext context = ModLoadingContext.get();
		// Client-only: a server without the mod is not a mismatch.
		context.registerExtensionPoint(IExtensionPoint.DisplayTest.class,
				() -> new IExtensionPoint.DisplayTest(() -> "client-only", (version, fromServer) -> true));
		//? if >=1.19 {
		context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> HHITScreens.createSettingsScreen(parent)));
		//?} else {
		/*context.registerExtensionPoint(ConfigGuiHandler.ConfigGuiFactory.class,
				() -> new ConfigGuiHandler.ConfigGuiFactory((minecraft, parent) -> HHITScreens.createSettingsScreen(parent)));
		*///?}
	}

	//? if >=1.19 {
	private static void registerKey(RegisterKeyMappingsEvent event) {
		event.register(HHITModClient.toggleKey());
	}
	//?}

	private static void registerCommands(RegisterClientCommandsEvent event) {
		HHITCommands.register(event.getDispatcher(), source -> new HHITChatFeedback());
	}

	private static void tick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.END)
			HHITModClient.tick();
	}
}
