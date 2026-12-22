package com.rickdomasco.hidehelditemtooltip;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?}

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HHITMod {
	public static final String MOD_ID = "hhitmod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private HHITMod() {
	}

	//? if >=1.21.11 {
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
	//?}
}
