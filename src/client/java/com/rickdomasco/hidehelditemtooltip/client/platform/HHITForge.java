package com.rickdomasco.hidehelditemtooltip.client.platform;

import com.rickdomasco.hidehelditemtooltip.HHITMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** The mod class on Forge. It touches nothing client-only, so a server with this jar still starts. */
@Mod(HHITMod.MOD_ID)
public class HHITForge {
	public HHITForge() {
		if (FMLEnvironment.dist == Dist.CLIENT)
			HHITForgeClient.start();
	}
}
