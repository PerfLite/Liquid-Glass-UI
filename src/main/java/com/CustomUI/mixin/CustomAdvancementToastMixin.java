package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AdvancementToast.class)
public abstract class CustomAdvancementToastMixin {

    @Unique
    private static final float CUSTOMUI$RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$INSET = 1.0f;

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassAdvancementToast(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        LiquidGlassRenderer.draw(
                graphics,
                x + CUSTOMUI$INSET, y + CUSTOMUI$INSET,
                width - CUSTOMUI$INSET * 2.0f, height - CUSTOMUI$INSET * 2.0f,
                CUSTOMUI$RADIUS, partialTick
        );
    }
}
