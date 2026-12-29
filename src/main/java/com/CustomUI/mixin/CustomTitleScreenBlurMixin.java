package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class CustomTitleScreenBlurMixin {

    @Inject(method = "renderPanorama", at = @At("TAIL"))
    private void customui$captureTitlePanoramaBlur(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        LiquidGlassRenderer.captureAndBlur(graphics, partialTick, LiquidGlassRenderer.DEFAULT_BLUR_RADIUS);
    }
}
