package com.rickdomasco.hidehelditemtooltip;

import com.rickdomasco.hidehelditemtooltip.client.HHITClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;

/** Also loaded by dedicated servers, so it must not touch client classes outside the {@link DistExecutor}. */
@Mod(HHITSettings.MOD_ID)
public final class HHITMod {
	public HHITMod() {
		// The other side does not need the mod.
		ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.DISPLAYTEST,
				() -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (remoteVersion, fromServer) -> true));
		DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> HHITClient::start);
	}
}
