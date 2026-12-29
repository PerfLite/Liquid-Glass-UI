package com.CustomUI.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AdvancementTab.class)
public abstract class CustomAdvancementTabContentsMixin {

    @Redirect(
        method = "drawContents",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"
        )
    )
    private void customui$hideVanillaBackgroundTiles(
            GuiGraphics graphics, ResourceLocation texture,
            int x, int y, float u, float v, int width, int height, int texWidth, int texHeight
    ) {
        // Skip opaque tiled biome backgrounds so frosted glass shines through the viewport
    }
}
