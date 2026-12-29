package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import com.CustomUI.ui.GlassTextures;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LockIconButton.class)
public abstract class CustomLockButtonMixin extends AbstractWidget {

    @Shadow
    public abstract boolean isLocked();

    @Unique
    private static final float CUSTOMUI$RADIUS = 6.0f;
    @Unique
    private static final float CUSTOMUI$INSET = 0.5f;

    protected CustomLockButtonMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassLockButton(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        if (!CustomUITheme.isGlassWidgetScreen(Minecraft.getInstance().screen)) {
            graphics.blitSprite(sprite, x, y, width, height);
            return;
        }

        float borderA = !this.active ? 0.16f : (this.isHoveredOrFocused() ? 0.72f : 0.34f);
        float tintA = this.isHoveredOrFocused() ? 0.48f : LiquidGlassRenderer.DEFAULT_TINT_A;
        LiquidGlassRenderer.drawCaptured(
                graphics,
                x + CUSTOMUI$INSET, y + CUSTOMUI$INSET,
                width - CUSTOMUI$INSET * 2.0f, height - CUSTOMUI$INSET * 2.0f,
                CUSTOMUI$RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                tintA,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                borderA
        );

        boolean locked = this.isLocked();
        float cx = x + width * 0.5f;
        float cy = y + height * 0.5f;
        float bodyW = 9.0f;
        float bodyH = 6.0f;
        float bodyX = cx - bodyW * 0.5f;
        float bodyY = cy - 0.0f;

        // Keep the taller symmetrical shackle silhouette for both states
        float shackleW = 5.6f;
        float shackleH = 6.5f;
        float shackleX = cx - shackleW * 0.5f;
        float shackleY = bodyY - 5.2f;
        var shackle = GlassTextures.LOCK_SHACKLE;

        if (locked) {
            graphics.enableScissor(x, y, x + width, Math.round(bodyY));
            shackle.draw(graphics, 0, 0, shackleX, shackleY, shackleW, shackleH, 0);
            graphics.disableScissor();
        } else {
            // Left leg stays anchored into the body while the right leg lifts to leave an open gap
            int midX = Math.round(cx);
            graphics.enableScissor(x, y, midX, Math.round(bodyY));
            shackle.draw(graphics, 0, 0, shackleX, shackleY, shackleW, shackleH, 0);
            graphics.disableScissor();

            graphics.enableScissor(midX, y, x + width, Math.round(bodyY - 2.4f));
            shackle.draw(graphics, 0, 0, shackleX, shackleY, shackleW, shackleH, 0);
            graphics.disableScissor();
        }

        // Padlock body + centered keyhole dot
        var body = GlassTextures.LOCK_BODY;
        body.draw(graphics, 0, 0, bodyX, bodyY, bodyW, bodyH, 0);
        GlassTextures.LOCK_KEYHOLE.draw(graphics, 0, 0, cx - 0.9f, bodyY + 1.9f, 1.8f, 2.2f, 0);
    }
}
