package com.CustomUI.mixin;

import com.CustomUI.ui.GlassTextures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RecipeButton.class)
public abstract class CustomRecipeSlotMixin extends AbstractWidget {

    @Unique
    private static final float CUSTOMUI$INSET = 1.0f;

    protected CustomRecipeSlotMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassRecipeSlot(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        boolean uncraftable = sprite.getPath().contains("uncraftable");
        boolean hovered = this.isHoveredOrFocused();
        var tex = uncraftable
                ? (hovered ? GlassTextures.RECIPE_UNCRAFTABLE_HOVER : GlassTextures.RECIPE_UNCRAFTABLE)
                : (hovered ? GlassTextures.RECIPE_CRAFTABLE_HOVER : GlassTextures.RECIPE_CRAFTABLE);
        tex.draw(
                graphics, 0, 0,
                x + CUSTOMUI$INSET, y + CUSTOMUI$INSET,
                width - CUSTOMUI$INSET * 2.0f, height - CUSTOMUI$INSET * 2.0f,
                0
        );
    }
}
