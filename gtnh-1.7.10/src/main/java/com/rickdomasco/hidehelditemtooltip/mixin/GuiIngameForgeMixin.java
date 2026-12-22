package com.rickdomasco.hidehelditemtooltip.mixin;

import com.rickdomasco.hidehelditemtooltip.HHITClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraftforge.client.GuiIngameForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips drawing the popup. Unlike the plain Forge jar this leaves the game's own fields alone, because many mods in the
 * pack also touch the HUD.
 */
@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class GuiIngameForgeMixin extends GuiIngame {
	private GuiIngameForgeMixin(Minecraft minecraft) {
		super(minecraft);
	}

	// The misspelled name is Forge's.
	@Inject(method = "renderToolHightlight(II)V", at = @At("HEAD"), cancellable = true)
	private void hhitmod$hideItemName(int width, int height, CallbackInfo callback) {
		if (remainingHighlightTicks > 0 && highlightingItemStack != null && HHITClient.hidesName(highlightingItemStack))
			callback.cancel();
	}
}
