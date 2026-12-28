package com.rickdomasco.hidehelditemtooltip.client.platform;

import com.rickdomasco.hidehelditemtooltip.client.HHITHotkey;
import com.rickdomasco.hidehelditemtooltip.client.HHITModClient;
import com.rickdomasco.hidehelditemtooltip.client.command.HHITCommands;
import com.rickdomasco.hidehelditemtooltip.client.command.HHITFeedback;
import net.fabricmc.api.ClientModInitializer;
//? if >=1.19 {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
//?} else {
/*import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v1.FabricClientCommandSource;
*///?}
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Starts the mod on Fabric. */
public class HHITFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HHITModClient.start(FabricLoader.getInstance().getConfigDir());
		//? if >=1.19 {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
				HHITCommands.register(dispatcher, HHITFabricClient::feedback));
		//?} else {
		/*HHITCommands.register(ClientCommandManager.DISPATCHER, HHITFabricClient::feedback);
		*///?}
		//? if >=26.1 {
		KeyMappingHelper.registerKeyMapping(HHITHotkey.key());
		//?} else {
		/*KeyBindingHelper.registerKeyBinding(HHITHotkey.key());
		*///?}
		ClientTickEvents.END_CLIENT_TICK.register(client -> HHITModClient.tick());
	}

	private static HHITFeedback feedback(FabricClientCommandSource source) {
		return new HHITFeedback() {
			@Override
			public void sendFeedback(Component message) {
				source.sendFeedback(message);
			}

			@Override
			public void sendError(Component message) {
				source.sendError(message);
			}

			@Override
			public ItemStack heldItem() {
				return source.getPlayer().getMainHandItem();
			}
		};
	}
}
