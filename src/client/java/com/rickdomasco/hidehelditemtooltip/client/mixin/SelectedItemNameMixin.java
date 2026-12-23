package com.rickdomasco.hidehelditemtooltip.client.mixin;

import com.rickdomasco.hidehelditemtooltip.client.HHITModClient;
//? if >=26.2 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
*///?} else {
import net.minecraft.client.gui.Gui;
//?}
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.2 {
/*@Mixin(Hud.class)
*///?} else {
@Mixin(Gui.class)
//?}
public class SelectedItemNameMixin {
	// The stack whose name is being drawn. It is updated once per tick, so it can lag behind the
	// item in the main hand for a frame or two when the hotbar slot changes.
	@Shadow
	private ItemStack lastToolHighlight;

	//? if neoforge && >=26.1 {
	/*// NeoForge adds a parameter that moves the name up when there are more rows of hearts, and calls this version.
	@Inject(method = "extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;I)V", at = @At("HEAD"), cancellable = true)
	*///?} else if >=26.1 {
	@Inject(method = "extractSelectedItemName", at = @At("HEAD"), cancellable = true)
	//?} else if neoforge {
	/*// The same, under the older name of the method.
	@Inject(method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V", at = @At("HEAD"), cancellable = true)
	*///?} else if forge && >=1.20 {
	/*// Forge does the same. The method is Forge's own, so its name is not remapped.
	@Inject(method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V", at = @At("HEAD"), cancellable = true, remap = false)
	*///?} else {
	/*@Inject(method = "renderSelectedItemName", at = @At("HEAD"), cancellable = true)
	*///?}
	//? if fabric && >=26.2 {
	/*private void hideHeldItemTooltip(GuiGraphicsExtractor extractor, CallbackInfo info) {
	*///?} else {
	private void hideHeldItemTooltip(CallbackInfo info) {
	//?}
		if (HHITModClient.shouldHideHeldItemTooltip(lastToolHighlight))
			info.cancel();
	}
}
