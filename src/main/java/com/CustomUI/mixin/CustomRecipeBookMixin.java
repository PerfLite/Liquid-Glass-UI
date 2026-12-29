package com.CustomUI.mixin;

import com.CustomUI.ui.GlassTextures;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeBookComponent.class)
public abstract class CustomRecipeBookMixin {

    @Unique
    private static final float CUSTOMUI$PANEL_PAD = 2.0f;
    @Unique
    private static final float CUSTOMUI$RIGHT_GAP = 8.0f;
    @Unique
    private static final float CUSTOMUI$PANEL_RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$SEARCH_PAD_X = 4.0f;
    @Unique
    private static final float CUSTOMUI$SEARCH_PAD_Y = 3.0f;
    @Unique
    private static final float CUSTOMUI$SEARCH_HEIGHT = 14.0f;
    @Unique
    private static final int CUSTOMUI$SEARCH_TEXT_OFFSET_X = 2;
    @Unique
    private static final int CUSTOMUI$SEARCH_TEXT_OFFSET_Y = 2;

    @Shadow
    private EditBox searchBox;

    @Inject(method = "initVisuals", at = @At("TAIL"))
    private void customui$styleSearchBox(CallbackInfo ci) {
        if (this.searchBox != null) {
            this.searchBox.setBordered(false);
            this.searchBox.setPosition(
                    this.searchBox.getX() + CUSTOMUI$SEARCH_TEXT_OFFSET_X,
                    this.searchBox.getY() + CUSTOMUI$SEARCH_TEXT_OFFSET_Y
            );
        }
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"
        )
    )
    private void customui$drawGlassRecipeBook(
            GuiGraphics graphics, ResourceLocation texture,
            int x, int y, int u, int v, int width, int height
    ) {
        LiquidGlassRenderer.drawCaptured(
                graphics,
                x - CUSTOMUI$PANEL_PAD,
                y - CUSTOMUI$PANEL_PAD - 2.0f,
                width + CUSTOMUI$PANEL_PAD - CUSTOMUI$RIGHT_GAP,
                height + CUSTOMUI$PANEL_PAD * 2.0f + 4.0f,
                CUSTOMUI$PANEL_RADIUS,
                LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                LiquidGlassRenderer.DEFAULT_TINT_A,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                LiquidGlassRenderer.DEFAULT_BORDER_A
        );

        if (this.searchBox != null && this.searchBox.isVisible()) {
            GlassTextures.SEARCH_BG.draw(
                    graphics, 0, 0,
                    this.searchBox.getX() - CUSTOMUI$SEARCH_PAD_X,
                    this.searchBox.getY() - CUSTOMUI$SEARCH_PAD_Y,
                    this.searchBox.getWidth() + CUSTOMUI$SEARCH_PAD_X,
                    CUSTOMUI$SEARCH_HEIGHT,
                    0
            );
        }
    }
}
