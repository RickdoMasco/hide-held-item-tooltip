package com.rickdomasco.hidehelditemtooltip;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** The mod class of the plain Forge jar. The GTNH jar has its own. */
@Mod(modid = HHITSettings.MOD_ID, name = "HHIT Mod", version = Tags.VERSION, acceptedMinecraftVersions = "[1.7.10]",
		acceptableRemoteVersions = "*", guiFactory = "com.rickdomasco.hidehelditemtooltip.HHITGuiFactory")
public final class HHITForgeMod {
	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		// A dedicated server has none of the classes used below.
		if (event.getSide().isServer())
			return;
		HHITClient.init(event.getModConfigurationDirectory().toPath());
		FMLCommonHandler.instance().bus().register(new PopupHider());
	}
}
