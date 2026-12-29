package com.CustomUI.mixin;

import com.CustomUI.ui.GlassTextures;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancementsScreen.class)
public abstract class CustomAdvancementsScreenMixin {

    @Unique
    private static final float CUSTOMUI$WINDOW_RADIUS = 5.0f;
    @Unique
    private static final int CUSTOMUI$WINDOW_PAD_X = 6;
    @Unique
    private static final int CUSTOMUI$INSIDE_X = 9;
    @Unique
    private static final int CUSTOMUI$INSIDE_Y = 18;
    @Unique
    private static final int CUSTOMUI$INSIDE_WIDTH = 234;
    @Unique
    private static final int CUSTOMUI$INSIDE_HEIGHT = 113;
    @Unique
    private static final int CUSTOMUI$TITLE_COLOR = 0xFFEAEAEF;

    @Inject(method = "render", at = @At("HEAD"))
    private void customui$captureBlur(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        LiquidGlassRenderer.captureAndBlur(graphics, partialTick, LiquidGlassRenderer.DEFAULT_BLUR_RADIUS);
    }

    @Inject(method = "renderInside", at = @At("HEAD"))
    private void customui$drawGlassWindowBeforeInside(
            GuiGraphics graphics, int mouseX, int mouseY, int left, int top, CallbackInfo ci
    ) {
        LiquidGlassRenderer.drawCaptured(
                graphics,
                left - CUSTOMUI$WINDOW_PAD_X, top,
                AdvancementsScreen.WINDOW_WIDTH + CUSTOMUI$WINDOW_PAD_X * 2, AdvancementsScreen.WINDOW_HEIGHT,
                CUSTOMUI$WINDOW_RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                LiquidGlassRenderer.DEFAULT_TINT_A,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                LiquidGlassRenderer.DEFAULT_BORDER_A
        );

        // Subtle tinted inner viewport behind advancement nodes and connecting lines
        GlassTextures.ADV_VIEWPORT_TINT.draw(
                graphics, 0, 0,
                left + CUSTOMUI$INSIDE_X - 0.5f,
                top + CUSTOMUI$INSIDE_Y - 0.5f,
                CUSTOMUI$INSIDE_WIDTH + 1.0f,
                CUSTOMUI$INSIDE_HEIGHT + 1.0f,
                0
        );
    }

    @Redirect(
        method = "renderWindow",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"
        )
    )
    private void customui$replaceVanillaWindow(
            GuiGraphics graphics, ResourceLocation texture,
            int x, int y, int u, int v, int width, int height
    ) {
        // Replaced by CUSTOMUI$VIEWPORT_TINT drawn behind the advancement tree
    }

    @Redirect(
        method = "renderWindow",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"
        )
    )
    private int customui$lightWindowTitle(
            GuiGraphics graphics, Font font, Component text, int x, int y, int color, boolean shadow
    ) {
        return graphics.drawString(font, text, x, y, CUSTOMUI$TITLE_COLOR, false);
    }
}
