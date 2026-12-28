package com.rickdomasco.hidehelditemtooltip.client.platform;

import com.rickdomasco.hidehelditemtooltip.HHITMod;
import com.rickdomasco.hidehelditemtooltip.client.HHITModClient;
import com.rickdomasco.hidehelditemtooltip.client.command.HHITChatFeedback;
import com.rickdomasco.hidehelditemtooltip.client.command.HHITCommands;
import com.rickdomasco.hidehelditemtooltip.client.screen.HHITScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** Starts the mod on a NeoForge client. A server with this jar does nothing. */
@Mod(value = HHITMod.MOD_ID, dist = Dist.CLIENT)
public class HHITNeoForge {
	public HHITNeoForge(IEventBus modBus, ModContainer container) {
		HHITModClient.start(FMLPaths.CONFIGDIR.get());
		modBus.addListener(RegisterKeyMappingsEvent.class, event -> event.register(HHITModClient.toggleKey()));
		NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class,
				event -> HHITCommands.register(event.getDispatcher(), source -> new HHITChatFeedback()));
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HHITModClient.tick());
		container.registerExtensionPoint(IConfigScreenFactory.class,
				(mod, parent) -> HHITScreens.createSettingsScreen(parent));
	}
}
