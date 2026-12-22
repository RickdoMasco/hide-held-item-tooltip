package com.rickdomasco.hidehelditemtooltip.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.rickdomasco.hidehelditemtooltip.client.HHITClient;
import net.minecraft.client.gui.IngameGui;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IngameGui.class)
public class SelectedItemNameMixin {
	// The stack whose name is being drawn. It is updated once per tick, so it can lag behind the
	// item in the main hand for a frame or two when the hotbar slot changes.
	@Shadow
	protected ItemStack lastToolHighlight;

	@Inject(method = "renderSelectedItemName", at = @At("HEAD"), cancellable = true)
	private void hideHeldItemTooltip(MatrixStack matrixStack, CallbackInfo info) {
		if (HHITClient.shouldHide(lastToolHighlight))
			info.cancel();
	}
}
