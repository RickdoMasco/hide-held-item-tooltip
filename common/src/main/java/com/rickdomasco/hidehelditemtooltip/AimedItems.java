package com.rickdomasco.hidehelditemtooltip;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Items of other mods that are held like a bow while they are used, but are no weapons. Being aimed like a bow is
 * otherwise a good sign of a modded gun or bow, so only these exceptions are listed. They are listed by class name,
 * because the mods are optional and their item IDs differ between Minecraft versions.
 */
public final class AimedItems {
	private static final Set<String> NO_WEAPONS = new HashSet<>(Arrays.asList(
			"blusunrize.immersiveengineering.common.items.DieselToolItem",
			"blusunrize.immersiveengineering.common.items.ItemDrill",
			"blusunrize.immersiveengineering.common.items.SurveyToolsItem",
			"com.bioxx.tfc.Items.Tools.ItemFirestarter",
			"com.bioxx.tfc.Items.Tools.ItemGoldPan",
			"com.github.alexthe666.iceandfire.item.ItemDragonHornActive",
			"com.hbm.items.special.ItemCigarette",
			"com.integral.forgottenrelics.items.ItemDimensionalMirror",
			"com.integral.forgottenrelics.items.ItemWeatherStone",
			"crazypants.enderio.base.item.rodofreturn.ItemRodOfReturn",
			"de.ellpeck.actuallyadditions.mod.items.ItemLeafBlower",
			"net.blay09.mods.waystones.item.BoundScrollItem",
			"net.blay09.mods.waystones.item.ItemBoundScroll",
			"net.blay09.mods.waystones.item.ItemReturnScroll",
			"net.blay09.mods.waystones.item.ItemWarpScroll",
			"net.blay09.mods.waystones.item.ItemWarpStone",
			"net.blay09.mods.waystones.item.WarpScrollItem",
			"net.blay09.mods.waystones.item.WarpStoneItem",
			"net.dries007.tfc.objects.items.ItemFireStarter",
			"net.dries007.tfc.objects.items.ItemGoldPan",
			"noppes.npcs.items.ItemMusicClarinet",
			"noppes.npcs.items.ItemMusicOracina",
			"noppes.npcs.items.ItemMusicViolin",
			"slimeknights.tconstruct.gadgets.item.ItemSlimeSling",
			"slimeknights.tconstruct.gadgets.item.slimesling.BaseSlimeSlingItem",
			"vazkii.botania.common.item.ItemGrassHorn",
			"vazkii.botania.common.item.ItemHorn",
			"vazkii.botania.common.item.ItemSextant",
			"vazkii.botania.common.item.relic.ItemFlugelEye",
			"vazkii.botania.common.item.rod.ItemSmeltRod",
			"vazkii.botania.common.item.rod.ItemTerraformRod",
			"vazkii.botania.common.item.rod.ItemTornadoRod",
			"vazkii.quark.misc.item.ItemHorseWhistle"));

	private AimedItems() {
	}

	/** Whether an item of this class, which is aimed like a bow, counts as a weapon. */
	public static boolean isWeapon(Class<?> itemClass) {
		return isWeapon(itemClass, NO_WEAPONS);
	}

	static boolean isWeapon(Class<?> itemClass, Set<String> noWeapons) {
		for (Class<?> type = itemClass; type != null; type = type.getSuperclass()) {
			if (noWeapons.contains(type.getName()))
				return false;
		}
		return true;
	}
}
