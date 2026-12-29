package com.CustomUI.mixin;

import com.CustomUI.ui.GlassTextures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen$GameModeSlot")
public abstract class CustomGameModeSlotMixin {

    @Unique
    private static final float CUSTOMUI$INSET = 0.5f;

    @Redirect(
        method = "drawSlot",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassSlot(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        GlassTextures.GAMEMODE_SLOT_BG.draw(
                graphics, 0, 0,
                x + CUSTOMUI$INSET, y + CUSTOMUI$INSET,
                width - CUSTOMUI$INSET * 2.0f, height - CUSTOMUI$INSET * 2.0f,
                0
        );
    }

    @Redirect(
        method = "drawSelection",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassSelection(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        GlassTextures.GAMEMODE_SLOT_SELECTED.draw(
                graphics, 0, 0,
                x + CUSTOMUI$INSET, y + CUSTOMUI$INSET,
                width - CUSTOMUI$INSET * 2.0f, height - CUSTOMUI$INSET * 2.0f,
                0
        );
    }
}
