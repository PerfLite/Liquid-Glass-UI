package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class CustomMenuPanoramaBlurMixin {

    @Inject(method = "renderPanorama", at = @At("TAIL"))
    private void customui$capturePanoramaBlur(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        if (CustomUITheme.isGlassMenuScreen((Screen) (Object) this)) {
            LiquidGlassRenderer.captureAndBlur(graphics, partialTick, LiquidGlassRenderer.DEFAULT_BLUR_RADIUS);
        }
    }
}
