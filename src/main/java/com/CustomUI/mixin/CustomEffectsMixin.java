package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EffectRenderingInventoryScreen.class)
public abstract class CustomEffectsMixin {

    @Unique
    private static final float CUSTOMUI$EFFECT_RADIUS = 7.0f;
    @Unique
    private static final float CUSTOMUI$EFFECT_INSET = 0.5f;

    @Redirect(
        method = "renderBackgrounds",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassEffectCard(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        LiquidGlassRenderer.drawCaptured(
                graphics,
                x + CUSTOMUI$EFFECT_INSET, y + CUSTOMUI$EFFECT_INSET,
                width - CUSTOMUI$EFFECT_INSET * 2.0f, height - CUSTOMUI$EFFECT_INSET * 2.0f,
                CUSTOMUI$EFFECT_RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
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
