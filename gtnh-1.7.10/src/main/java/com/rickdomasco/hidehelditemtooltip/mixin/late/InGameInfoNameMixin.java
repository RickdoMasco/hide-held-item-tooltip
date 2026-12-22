package com.rickdomasco.hidehelditemtooltip.mixin.late;

import com.github.lunatrius.ingameinfo.tag.TagPlayerEquipment;
import com.rickdomasco.hidehelditemtooltip.HHITClient;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The info HUD of the pack also writes the name of the held item, at the left of the screen. */
@Mixin(value = TagPlayerEquipment.Name.class, remap = false)
public abstract class InGameInfoNameMixin extends TagPlayerEquipment {
	private static final int HELD_ITEM = -1;

	private InGameInfoNameMixin(int slot) {
		super(slot);
	}

	@Inject(method = "getValue()Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
	private void hhitmod$hideItemName(CallbackInfoReturnable<String> callback) {
		// The same class is used for the names of the worn armor, which stay.
		if (slot != HELD_ITEM)
			return;
		ItemStack stack = getItemStack(slot);
		if (stack != null && HHITClient.hidesName(stack))
			callback.setReturnValue("");
	}
}
