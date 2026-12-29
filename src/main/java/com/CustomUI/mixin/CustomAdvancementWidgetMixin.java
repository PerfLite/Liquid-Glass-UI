package com.CustomUI.mixin;

import com.CustomUI.ui.GlassTextures;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AdvancementWidget.class)
public abstract class CustomAdvancementWidgetMixin {

    @Shadow
    private int width;

    @Unique
    private static final float CUSTOMUI$CARD_RADIUS = 5.0f;
    @Unique
    private static final int CUSTOMUI$HEADER_TRIM_Y = 2;

    @Redirect(
        method = "drawHover",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassHoverBox(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        if (sprite.getPath().endsWith("title_box")) {
            LiquidGlassRenderer.drawCaptured(
                    graphics,
                    x, y, width, height,
                    CUSTOMUI$CARD_RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                    LiquidGlassRenderer.DEFAULT_TINT_R,
                    LiquidGlassRenderer.DEFAULT_TINT_G,
                    LiquidGlassRenderer.DEFAULT_TINT_B,
                    0.78f,
                    LiquidGlassRenderer.DEFAULT_BORDER_R,
                    LiquidGlassRenderer.DEFAULT_BORDER_G,
                    LiquidGlassRenderer.DEFAULT_BORDER_B,
                    0.34f
            );
            return;
        }
        graphics.blitSprite(sprite, x, y, width, height);
    }

    @Redirect(
        method = "drawHover",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V"
        )
    )
    private void customui$drawGlassTitleBar(
            GuiGraphics graphics, ResourceLocation sprite,
            int texWidth, int texHeight, int u, int v,
            int x, int y, int width, int height
    ) {
        // Vanilla splits the title bar into left (u == 0) and right (u > 0) halves;
        // draw one unified full-width bar on the left half to eliminate the center seam.
        if (u != 0) {
            return;
        }
        boolean obtained = sprite.getPath().contains("obtained") && !sprite.getPath().contains("unobtained");
        var bar = obtained ? GlassTextures.ADV_TITLE_OBTAINED : GlassTextures.ADV_TITLE_UNOBTAINED;
        bar.draw(graphics, 0, 0, x, y, this.width, height - CUSTOMUI$HEADER_TRIM_Y, 0);
    }
}
