package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Gui.class)
public abstract class CustomHudEffectsMixin {

    @Unique
    private static final float CUSTOMUI$RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$AMBIENT_BORDER_R = 0.34f;
    @Unique
    private static final float CUSTOMUI$AMBIENT_BORDER_G = 0.82f;
    @Unique
    private static final float CUSTOMUI$AMBIENT_BORDER_B = 1.0f;
    @Unique
    private static final float CUSTOMUI$AMBIENT_BORDER_A = 0.65f;

    @Redirect(
        method = "renderEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassHudEffect(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        String path = sprite.getPath();
        if (path.endsWith("effect_background_ambient") || path.endsWith("effect_background")) {
            boolean ambient = path.endsWith("ambient");
            float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
            if (LiquidGlassRenderer.captureAndBlur(graphics, partialTick, LiquidGlassRenderer.DEFAULT_BLUR_RADIUS)) {
                LiquidGlassRenderer.drawCaptured(
                        graphics,
                        x, y, width, height,
                        CUSTOMUI$RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                        LiquidGlassRenderer.DEFAULT_TINT_R,
                        LiquidGlassRenderer.DEFAULT_TINT_G,
                        LiquidGlassRenderer.DEFAULT_TINT_B,
                        LiquidGlassRenderer.DEFAULT_TINT_A,
                        ambient ? CUSTOMUI$AMBIENT_BORDER_R : LiquidGlassRenderer.DEFAULT_BORDER_R,
                        ambient ? CUSTOMUI$AMBIENT_BORDER_G : LiquidGlassRenderer.DEFAULT_BORDER_G,
                        ambient ? CUSTOMUI$AMBIENT_BORDER_B : LiquidGlassRenderer.DEFAULT_BORDER_B,
                        ambient ? CUSTOMUI$AMBIENT_BORDER_A : LiquidGlassRenderer.DEFAULT_BORDER_A
                );
                return;
            }
        }
        graphics.blitSprite(sprite, x, y, width, height);
    }
}
