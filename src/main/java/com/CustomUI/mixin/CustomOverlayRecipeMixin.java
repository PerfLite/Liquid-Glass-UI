package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(OverlayRecipeComponent.class)
public abstract class CustomOverlayRecipeMixin {

    @Unique
    private static final float CUSTOMUI$RADIUS = 6.0f;

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassOverlay(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        LiquidGlassRenderer.drawCaptured(
                graphics,
                x, y, width, height,
                CUSTOMUI$RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                LiquidGlassRenderer.DEFAULT_TINT_A,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                LiquidGlassRenderer.DEFAULT_BORDER_A
        );
    }
}
