package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EditBox.class)
public abstract class CustomEditBoxMixin extends AbstractWidget {

    @Unique
    private static final float CUSTOMUI$RADIUS = 5.0f;
    @Unique
    private static final float CUSTOMUI$INSET = 0.5f;
    @Unique
    private static final float CUSTOMUI$BORDER_IDLE_A = 0.36f;
    @Unique
    private static final float CUSTOMUI$BORDER_FOCUS_A = 0.78f;

    protected CustomEditBoxMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassEditBox(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        if (!CustomUITheme.isGlassMenuScreen(Minecraft.getInstance().screen)) {
            graphics.blitSprite(sprite, x, y, width, height);
            return;
        }
        float borderA = this.isHoveredOrFocused() ? CUSTOMUI$BORDER_FOCUS_A : CUSTOMUI$BORDER_IDLE_A;
        LiquidGlassRenderer.drawCaptured(
                graphics,
                x + CUSTOMUI$INSET, y + CUSTOMUI$INSET,
                width - CUSTOMUI$INSET * 2.0f, height - CUSTOMUI$INSET * 2.0f,
                CUSTOMUI$RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                0.70f,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                borderA
        );
    }
}
