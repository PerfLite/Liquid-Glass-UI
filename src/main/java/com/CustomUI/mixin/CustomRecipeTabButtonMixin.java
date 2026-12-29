package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.StateSwitchingButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RecipeBookTabButton.class)
public abstract class CustomRecipeTabButtonMixin extends StateSwitchingButton {

    @Unique
    private static final float CUSTOMUI$TAB_RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$TAB_OVERDRAW = 8.0f;
    @Unique
    private static final int CUSTOMUI$SCISSOR_PAD = 2;
    @Unique
    private static final int CUSTOMUI$ACTIVE_CLIP_OFFSET = 30;
    @Unique
    private static final int CUSTOMUI$IDLE_CLIP_OFFSET = 28;
    @Unique
    private static final float CUSTOMUI$BORDER_IDLE_A = 0.24f;
    @Unique
    private static final float CUSTOMUI$BORDER_IDLE_W = 0.85f;
    @Unique
    private static final float CUSTOMUI$TAB_Y_INSET = 1.0f;
    @Unique
    private static final int CUSTOMUI$ACTIVE_SCISSOR_OVERLAP = 1;
    @Unique
    private static final float CUSTOMUI$SEAM_X_OFFSET = 0.0f;
    @Unique
    private static final float CUSTOMUI$SEAM_WIDTH = 2.0f;
    @Unique
    private static final float CUSTOMUI$SEAM_INSET = 2.25f;

    @Unique
    private static final float CUSTOMUI$DUAL_ICON_SCALE = 0.80f;
    @Unique
    private static final float CUSTOMUI$DUAL_ICON_OFFSET_X = -1.5f;
    @Unique
    private static final float CUSTOMUI$DUAL_ICON_SECOND_SHIFT_X = -2.5f;

    @Shadow
    @Final
    private RecipeBookCategories category;

    protected CustomRecipeTabButtonMixin(int x, int y, int width, int height, boolean initialState) {
        super(x, y, width, height, initialState);
    }

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassTab(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        boolean active = this.isStateTriggered;
        int clipRight = x + (active ? CUSTOMUI$ACTIVE_CLIP_OFFSET : CUSTOMUI$IDLE_CLIP_OFFSET);
        float drawW = (clipRight - x) + CUSTOMUI$TAB_OVERDRAW;

        float borderA = active ? LiquidGlassRenderer.DEFAULT_BORDER_A : CUSTOMUI$BORDER_IDLE_A;
        float borderW = active ? LiquidGlassRenderer.DEFAULT_BORDER_WIDTH : CUSTOMUI$BORDER_IDLE_W;

        int scissorRight = active ? clipRight + CUSTOMUI$ACTIVE_SCISSOR_OVERLAP : clipRight;

        graphics.enableScissor(x - CUSTOMUI$SCISSOR_PAD, y - CUSTOMUI$SCISSOR_PAD, scissorRight, y + height + CUSTOMUI$SCISSOR_PAD);
        LiquidGlassRenderer.drawCaptured(
                graphics,
                x, y + CUSTOMUI$TAB_Y_INSET,
                drawW, height - CUSTOMUI$TAB_Y_INSET * 2.0f,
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

        // Erase the left panel border segment strictly between the active tab's top and bottom borders
        if (active) {
            LiquidGlassRenderer.drawCaptured(
                    graphics,
                    clipRight + CUSTOMUI$SEAM_X_OFFSET, y + CUSTOMUI$SEAM_INSET,
                    CUSTOMUI$SEAM_WIDTH, height - CUSTOMUI$SEAM_INSET * 2.0f,
                    0.0f, 0.0f,
                    LiquidGlassRenderer.DEFAULT_TINT_R,
                    LiquidGlassRenderer.DEFAULT_TINT_G,
                    LiquidGlassRenderer.DEFAULT_TINT_B,
                    LiquidGlassRenderer.DEFAULT_TINT_A,
                    0.0f, 0.0f, 0.0f, 0.0f
            );
        }
    }

    @Redirect(
        method = "renderIcon",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderFakeItem(Lnet/minecraft/world/item/ItemStack;II)V"
        )
    )
    private void customui$fitDualTabIcons(GuiGraphics graphics, ItemStack stack, int x, int y) {
        if (this.category.getIconItems().size() == 2) {
            int activeOffset = this.isStateTriggered ? -2 : 0;
            boolean isSecond = x > this.getX() + 8 + activeOffset;
            float shiftX = CUSTOMUI$DUAL_ICON_OFFSET_X + (isSecond ? CUSTOMUI$DUAL_ICON_SECOND_SHIFT_X : 0.0f);
            float centerX = x + 8.0f + shiftX;
            float centerY = y + 8.0f;
            graphics.pose().pushPose();
            graphics.pose().translate(centerX, centerY, 0.0f);
            graphics.pose().scale(CUSTOMUI$DUAL_ICON_SCALE, CUSTOMUI$DUAL_ICON_SCALE, 1.0f);
            graphics.renderFakeItem(stack, -8, -8);
            graphics.pose().popPose();
            return;
        }
        graphics.renderFakeItem(stack, x, y);
    }
}
