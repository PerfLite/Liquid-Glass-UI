package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RecipeToast.class)
public abstract class CustomRecipeToastMixin {

    @Unique
    private static final float CUSTOMUI$RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$INSET = 1.0f;
    @Unique
    private static final int CUSTOMUI$TITLE_COLOR = 0xFFD8B4FE;
    @Unique
    private static final int CUSTOMUI$DESC_COLOR = 0xFFEAEAEF;

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassRecipeToast(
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

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"
        )
    )
    private int customui$lightRecipeToastText(
            GuiGraphics graphics, Font font, Component text, int x, int y, int color, boolean shadow
    ) {
        int lightColor = (y <= 10) ? CUSTOMUI$TITLE_COLOR : CUSTOMUI$DESC_COLOR;
        return graphics.drawString(font, text, x, y, lightColor, true);
    }
}
