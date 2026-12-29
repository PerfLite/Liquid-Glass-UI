package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.advancements.AdvancementTabType")
public abstract class CustomAdvancementTabMixin {

    @Unique
    private static final float CUSTOMUI$TAB_RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$OVERDRAW = 8.0f;
    @Unique
    private static final int CUSTOMUI$SCISSOR_PAD = 2;
    @Unique
    private static final float CUSTOMUI$BORDER_IDLE_A = 0.24f;
    @Unique
    private static final float CUSTOMUI$BORDER_IDLE_W = 0.85f;
    @Unique
    private static final float CUSTOMUI$SEAM_THICKNESS = 2.4f;
    @Unique
    private static final float CUSTOMUI$SEAM_INSET = 1.15f;

    @Shadow
    @Final
    private int width;
    @Shadow
    @Final
    private int height;

    @Unique
    private boolean customui$selected;
    @Unique
    private int customui$windowLeft;
    @Unique
    private int customui$windowTop;

    @Inject(method = "draw", at = @At("HEAD"))
    private void customui$captureTabState(
            GuiGraphics graphics, int windowLeft, int windowTop, boolean selected, int index, CallbackInfo ci
    ) {
        this.customui$selected = selected;
        this.customui$windowLeft = windowLeft;
        this.customui$windowTop = windowTop;
    }

    @Redirect(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassTab(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        String name = ((Enum<?>) (Object) this).name();
        boolean active = this.customui$selected;
        float borderA = active ? LiquidGlassRenderer.DEFAULT_BORDER_A : CUSTOMUI$BORDER_IDLE_A;
        float borderW = active ? LiquidGlassRenderer.DEFAULT_BORDER_WIDTH : CUSTOMUI$BORDER_IDLE_W;

        int winLeft = this.customui$windowLeft;
        int winTop = this.customui$windowTop;
        int winRight = winLeft + AdvancementsScreen.WINDOW_WIDTH;
        int winBottom = winTop + AdvancementsScreen.WINDOW_HEIGHT;

        float drawX = x;
        float drawY = y;
        float drawW = width;
        float drawH = height;

        int scLeft = x - CUSTOMUI$SCISSOR_PAD;
        int scTop = y - CUSTOMUI$SCISSOR_PAD;
        int scRight = x + width + CUSTOMUI$SCISSOR_PAD;
        int scBottom = y + height + CUSTOMUI$SCISSOR_PAD;

        float seamX = 0.0f;
        float seamY = 0.0f;
        float seamW = 0.0f;
        float seamH = 0.0f;

        switch (name) {
            case "ABOVE" -> {
                drawH = (winTop - y) + CUSTOMUI$OVERDRAW;
                scBottom = active ? winTop + 1 : winTop;
                seamX = x + CUSTOMUI$SEAM_INSET;
                seamY = winTop - 0.2f;
                seamW = width - CUSTOMUI$SEAM_INSET * 2.0f;
                seamH = CUSTOMUI$SEAM_THICKNESS;
            }
            case "BELOW" -> {
                drawY = winBottom - CUSTOMUI$OVERDRAW;
                drawH = (y + height) - drawY;
                scTop = active ? winBottom - 1 : winBottom;
                seamX = x + CUSTOMUI$SEAM_INSET;
                seamY = winBottom - CUSTOMUI$SEAM_THICKNESS + 0.2f;
                seamW = width - CUSTOMUI$SEAM_INSET * 2.0f;
                seamH = CUSTOMUI$SEAM_THICKNESS;
            }
            case "LEFT" -> {
                drawW = (winLeft - x) + CUSTOMUI$OVERDRAW;
                scRight = active ? winLeft + 1 : winLeft;
                seamX = winLeft - 0.2f;
                seamY = y + CUSTOMUI$SEAM_INSET;
                seamW = CUSTOMUI$SEAM_THICKNESS;
                seamH = height - CUSTOMUI$SEAM_INSET * 2.0f;
            }
            case "RIGHT" -> {
                drawX = winRight - CUSTOMUI$OVERDRAW;
                drawW = (x + width) - drawX;
                scLeft = active ? winRight - 1 : winRight;
                seamX = winRight - CUSTOMUI$SEAM_THICKNESS + 0.2f;
                seamY = y + CUSTOMUI$SEAM_INSET;
                seamW = CUSTOMUI$SEAM_THICKNESS;
                seamH = height - CUSTOMUI$SEAM_INSET * 2.0f;
            }
            default -> {
                graphics.blitSprite(sprite, x, y, width, height);
                return;
            }
        }

        graphics.enableScissor(scLeft, scTop, scRight, scBottom);
        LiquidGlassRenderer.drawCaptured(
                graphics,
                drawX, drawY, drawW, drawH,
                CUSTOMUI$TAB_RADIUS, borderW,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                LiquidGlassRenderer.DEFAULT_TINT_A,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                borderA
        );
        graphics.disableScissor();

        if (active) {
            LiquidGlassRenderer.drawCaptured(
                    graphics,
                    seamX, seamY, seamW, seamH,
                    0.0f, 0.0f,
                    LiquidGlassRenderer.DEFAULT_TINT_R,
                    LiquidGlassRenderer.DEFAULT_TINT_G,
                    LiquidGlassRenderer.DEFAULT_TINT_B,
                    LiquidGlassRenderer.DEFAULT_TINT_A,
                    0.0f, 0.0f, 0.0f, 0.0f
            );
        }
    }
}
