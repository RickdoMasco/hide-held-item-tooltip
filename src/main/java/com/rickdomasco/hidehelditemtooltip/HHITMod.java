package com.rickdomasco.hidehelditemtooltip;

import net.fabricmc.api.ModInitializer;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?}

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HHITMod implements ModInitializer {
	public static final String MOD_ID = "hhitmod";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
	}

	//? if >=1.21.11 {
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
	//?}
}
