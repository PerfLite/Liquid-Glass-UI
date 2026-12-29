package com.CustomUI.mixin;

import com.CustomUI.ui.GlassTextures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$OverlayRecipeButton")
public abstract class CustomOverlayRecipeButtonMixin {

    @Unique
    private static final float CUSTOMUI$INSET = 0.5f;

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassOverlaySlot(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        String path = sprite.getPath();
        boolean disabled = path.contains("disabled");
        boolean highlighted = path.contains("highlighted");

        var tex = disabled
                ? (highlighted ? GlassTextures.OVERLAY_UNCRAFTABLE_HOVER : GlassTextures.OVERLAY_UNCRAFTABLE)
                : (highlighted ? GlassTextures.OVERLAY_CRAFTABLE_HOVER : GlassTextures.OVERLAY_CRAFTABLE);

        tex.draw(graphics, 0, 0,
                x + CUSTOMUI$INSET, y + CUSTOMUI$INSET,
                width - CUSTOMUI$INSET * 2.0f, height - CUSTOMUI$INSET * 2.0f,
                0);
    }
}
