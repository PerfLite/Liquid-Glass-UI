package com.CustomUI.mixin;

import com.CustomUI.ui.CustomBeaconScreen;
import com.CustomUI.ui.GlassTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.BeaconScreen$BeaconScreenButton")
public abstract class CustomBeaconButtonMixin extends AbstractButton {

    @Shadow
    public abstract boolean isSelected();

    protected CustomBeaconButtonMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassBeaconButton(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        if (Minecraft.getInstance().screen instanceof CustomBeaconScreen) {
            var tex = !this.active
                    ? GlassTextures.BEACON_BTN_DISABLED
                    : (this.isSelected() ? GlassTextures.BEACON_BTN_SELECTED
                    : (this.isHoveredOrFocused() ? GlassTextures.BEACON_BTN_HOVER : GlassTextures.BEACON_BTN_DEFAULT));
            tex.draw(graphics, 0, 0, x + 0.5f, y + 0.5f, width - 1.0f, height - 1.0f, 0);
            return;
        }
        graphics.blitSprite(sprite, x, y, width, height);
    }
}
