package com.CustomUI.mixin;

import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameModeSwitcherScreen.class)
public abstract class CustomGameModeSwitcherMixin {

    @Unique
    private static final float CUSTOMUI$RADIUS = 8.0f;

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"
        )
    )
    private void customui$drawGlassSwitcher(
            GuiGraphics graphics, ResourceLocation texture,
            int x, int y, float u, float v, int width, int height, int texWidth, int texHeight
    ) {
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        LiquidGlassRenderer.draw(graphics, x, y, width, height, CUSTOMUI$RADIUS, partialTick);
    }
}
