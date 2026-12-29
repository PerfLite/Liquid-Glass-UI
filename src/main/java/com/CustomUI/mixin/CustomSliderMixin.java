package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import com.CustomUI.ui.GlassTextures;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractSliderButton.class)
public abstract class CustomSliderMixin extends AbstractWidget {

    @Unique
    private static final float CUSTOMUI$TRACK_RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$TRACK_INSET = 0.5f;
    @Unique
    private static final float CUSTOMUI$HANDLE_INSET_Y = 2.0f;

    protected CustomSliderMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassSlider(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        if (!CustomUITheme.isGlassWidgetScreen(Minecraft.getInstance().screen)) {
            graphics.blitSprite(sprite, x, y, width, height);
            return;
        }

        boolean highlighted = this.isHovered()
                || (this.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard());
        if (sprite.getPath().contains("handle")) {
            var handle = highlighted ? GlassTextures.SLIDER_HANDLE_HOVER : GlassTextures.SLIDER_HANDLE_IDLE;
            handle.draw(
                    graphics, 0, 0,
                    x + 1.0f, y + CUSTOMUI$HANDLE_INSET_Y,
                    width - 2.0f, height - CUSTOMUI$HANDLE_INSET_Y * 2.0f,
                    0
            );
        } else {
            float borderA = highlighted ? 0.65f : 0.34f;
            LiquidGlassRenderer.drawCaptured(
                    graphics,
                    x + CUSTOMUI$TRACK_INSET, y + CUSTOMUI$TRACK_INSET,
                    width - CUSTOMUI$TRACK_INSET * 2.0f, height - CUSTOMUI$TRACK_INSET * 2.0f,
                    CUSTOMUI$TRACK_RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                    LiquidGlassRenderer.DEFAULT_TINT_R,
                    LiquidGlassRenderer.DEFAULT_TINT_G,
                    LiquidGlassRenderer.DEFAULT_TINT_B,
                    LiquidGlassRenderer.DEFAULT_TINT_A,
                    LiquidGlassRenderer.DEFAULT_BORDER_R,
                    LiquidGlassRenderer.DEFAULT_BORDER_G,
                    LiquidGlassRenderer.DEFAULT_BORDER_B,
                    borderA
            );
        }
    }
}
