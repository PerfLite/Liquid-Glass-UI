package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractButton.class)
public abstract class CustomButtonMixin extends AbstractWidget {

    @Unique
    private static final float CUSTOMUI$BTN_RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$BTN_INSET = 0.5f;
    @Unique
    private static final float CUSTOMUI$BORDER_DEFAULT_A = 0.34f;
    @Unique
    private static final float CUSTOMUI$BORDER_HOVER_A = 0.72f;
    @Unique
    private static final float CUSTOMUI$BORDER_DISABLED_A = 0.16f;

    protected CustomButtonMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassButton(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        if (CustomUITheme.isGlassWidgetScreen(Minecraft.getInstance().screen)) {
            boolean highlighted = this.isHovered()
                    || (this.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard());
            float borderA = !this.active
                    ? CUSTOMUI$BORDER_DISABLED_A
                    : (highlighted ? CUSTOMUI$BORDER_HOVER_A : CUSTOMUI$BORDER_DEFAULT_A);
            float tintA = highlighted ? 0.48f : LiquidGlassRenderer.DEFAULT_TINT_A;
            LiquidGlassRenderer.drawCaptured(
                    graphics,
                    x + CUSTOMUI$BTN_INSET, y + CUSTOMUI$BTN_INSET,
                    width - CUSTOMUI$BTN_INSET * 2.0f, height - CUSTOMUI$BTN_INSET * 2.0f,
                    CUSTOMUI$BTN_RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                    LiquidGlassRenderer.DEFAULT_TINT_R,
                    LiquidGlassRenderer.DEFAULT_TINT_G,
                    LiquidGlassRenderer.DEFAULT_TINT_B,
                    tintA,
                    LiquidGlassRenderer.DEFAULT_BORDER_R,
                    LiquidGlassRenderer.DEFAULT_BORDER_G,
                    LiquidGlassRenderer.DEFAULT_BORDER_B,
                    borderA
            );
            return;
        }
        graphics.blitSprite(sprite, x, y, width, height);
    }
}
