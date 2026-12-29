package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ImageButton.class)
public abstract class CustomImageButtonMixin {

    @Unique
    private static final float CUSTOMUI$BTN_RADIUS = 5.0f;
    @Unique
    private static final float CUSTOMUI$BTN_INSET = 0.5f;
    @Unique
    private static final ItemStack CUSTOMUI$BOOK_ICON = new ItemStack(Items.KNOWLEDGE_BOOK);

    @Shadow
    @Final
    protected WidgetSprites sprites;

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassRecipeBookButton(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        if (this.sprites == RecipeBookComponent.RECIPE_BUTTON_SPRITES) {
            LiquidGlassRenderer.drawCaptured(
                    graphics,
                    x + CUSTOMUI$BTN_INSET,
                    y + CUSTOMUI$BTN_INSET,
                    width - CUSTOMUI$BTN_INSET * 2.0f,
                    height - CUSTOMUI$BTN_INSET * 2.0f,
                    CUSTOMUI$BTN_RADIUS,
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
            graphics.pose().pushPose();
            graphics.pose().translate(x + (width - 12.0f) * 0.5f, y + (height - 12.0f) * 0.5f, 0.0f);
            graphics.pose().scale(0.75f, 0.75f, 1.0f);
            graphics.renderFakeItem(CUSTOMUI$BOOK_ICON, 0, 0);
            graphics.pose().popPose();
            return;
        }
        graphics.blitSprite(sprite, x, y, width, height);
    }
}
