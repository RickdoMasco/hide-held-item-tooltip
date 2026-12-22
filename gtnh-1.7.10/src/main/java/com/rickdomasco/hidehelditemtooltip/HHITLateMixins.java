package com.rickdomasco.hidehelditemtooltip;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Mixins into other mods. UniMixins finds this class and loads them once those mods can be reached. */
@LateMixin
public final class HHITLateMixins implements ILateMixinLoader {
	@Override
	public String getMixinConfig() {
		return "mixins.hhitmod.late.json";
	}

	@Override
	public List<String> getMixins(Set<String> loadedMods) {
		return loadedMods.contains("InGameInfoXML")
				? Collections.singletonList("InGameInfoNameMixin")
				: Collections.emptyList();
	}
}
