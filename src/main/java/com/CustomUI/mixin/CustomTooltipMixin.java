package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TooltipRenderUtil.class)
public abstract class CustomTooltipMixin {

    @Unique
    private static final float CUSTOMUI$TOOLTIP_PAD = 4.0f;
    @Unique
    private static final float CUSTOMUI$TOOLTIP_RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$TOOLTIP_BORDER_W = 1.0f;
    @Unique
    private static final float CUSTOMUI$TOOLTIP_TINT_A = 0.72f;
    @Unique
    private static final float CUSTOMUI$TOOLTIP_BORDER_A = 0.42f;

    @Inject(
        method = "renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIIIIIII)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void customui$renderGlassTooltip(
            GuiGraphics graphics, int x, int y, int width, int height, int z,
            int backgroundTop, int backgroundBottom, int borderTop, int borderBottom,
            CallbackInfo ci
    ) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0f, 0.0f, (float) z);
        LiquidGlassRenderer.drawCaptured(
                graphics,
                x - CUSTOMUI$TOOLTIP_PAD,
                y - CUSTOMUI$TOOLTIP_PAD,
                width + CUSTOMUI$TOOLTIP_PAD * 2.0f,
                height + CUSTOMUI$TOOLTIP_PAD * 2.0f,
                CUSTOMUI$TOOLTIP_RADIUS,
                CUSTOMUI$TOOLTIP_BORDER_W,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                CUSTOMUI$TOOLTIP_TINT_A,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                CUSTOMUI$TOOLTIP_BORDER_A
        );
        graphics.pose().popPose();
        ci.cancel();
    }
}
