package com.rickdomasco.hidehelditemtooltip;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** The mod class of the GTNH jar. */
@Mod(modid = HHITSettings.MOD_ID, name = "HHIT Mod (GTNH)", version = Tags.VERSION,
		acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*",
		guiFactory = "com.rickdomasco.hidehelditemtooltip.HHITGuiFactory")
public final class HHITGtnhMod {
	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		// A dedicated server has none of the classes used below.
		if (event.getSide().isClient())
			HHITClient.init(event.getModConfigurationDirectory().toPath());
	}
}
