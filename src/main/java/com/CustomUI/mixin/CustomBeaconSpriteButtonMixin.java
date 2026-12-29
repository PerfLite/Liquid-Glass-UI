package com.CustomUI.mixin;

import com.CustomUI.ui.CustomBeaconScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.BeaconScreen$BeaconSpriteScreenButton")
public abstract class CustomBeaconSpriteButtonMixin {

    @Unique
    private static final int CUSTOMUI$CANCEL_OFFSET_X = 1;

    @Redirect(
        method = "renderIcon",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$centerBeaconIcon(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        int offsetX = 0;
        if (Minecraft.getInstance().screen instanceof CustomBeaconScreen
                && sprite.getPath().endsWith("cancel")) {
            offsetX = CUSTOMUI$CANCEL_OFFSET_X;
        }
        graphics.blitSprite(sprite, x + offsetX, y, width, height);
    }
}
