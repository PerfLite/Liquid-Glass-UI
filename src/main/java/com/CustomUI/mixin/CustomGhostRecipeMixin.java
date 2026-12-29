package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import com.CustomUI.ui.GlassTextures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.recipebook.GhostRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GhostRecipe.class)
public abstract class CustomGhostRecipeMixin {

    @Unique
    private static final float CUSTOMUI$INSET = 0.5f;
    @Unique
    private static final int CUSTOMUI$RESULT_FILL_SIZE = 24;

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"
        )
    )
    private void customui$roundGhostHighlight(GuiGraphics graphics, int minX, int minY, int maxX, int maxY, int color) {
        int rawW = maxX - minX;
        if (rawW >= CUSTOMUI$RESULT_FILL_SIZE) {
            float size = 20.0f - CUSTOMUI$INSET * 2.0f;
            GlassTextures.GHOST_MISSING_RESULT.draw(
                    graphics, 0, 0,
                    minX + 2.0f + CUSTOMUI$INSET,
                    minY + 2.0f + CUSTOMUI$INSET,
                    size, size,
                    0
            );
        } else {
            float size = CustomUITheme.SLOT_SIZE - CUSTOMUI$INSET * 2.0f;
            GlassTextures.GHOST_MISSING_SLOT.draw(
                    graphics, 0, 0,
                    minX - 1.0f + CUSTOMUI$INSET,
                    minY - 1.0f + CUSTOMUI$INSET,
                    size, size,
                    0
            );
        }
    }
}
