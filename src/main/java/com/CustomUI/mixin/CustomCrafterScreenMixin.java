package com.CustomUI.mixin;

import com.CustomUI.ui.CustomCrafterScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrafterScreen.class)
public abstract class CustomCrafterScreenMixin {

    @Inject(method = "renderRedstone", at = @At("HEAD"), cancellable = true)
    private void customui$hideVanillaRedstoneArrow(GuiGraphics graphics, CallbackInfo ci) {
        if ((Object) this instanceof CustomCrafterScreen) {
            ci.cancel();
        }
    }
}
