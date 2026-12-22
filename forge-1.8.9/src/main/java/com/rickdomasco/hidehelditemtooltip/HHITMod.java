package com.rickdomasco.hidehelditemtooltip;

import com.rickdomasco.hidehelditemtooltip.client.HHITClient;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/** Client only: a dedicated server skips the mod, and servers without it can be joined. */
@Mod(modid = HHITSettings.MOD_ID, name = "HHIT Mod", clientSideOnly = true, acceptableRemoteVersions = "*",
		guiFactory = "com.rickdomasco.hidehelditemtooltip.client.HHITGuiFactory")
public final class HHITMod {
	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		HHITClient.load(event.getModConfigurationDirectory().toPath());
	}

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		HHITClient.register();
	}
}
