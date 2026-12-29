package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import com.CustomUI.ui.GlassTextures;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSelectionList.class)
public abstract class CustomSelectionListMixin extends AbstractWidget {

    @Unique
    private static final float CUSTOMUI$TRACK_WIDTH = 4.0f;
    @Unique
    private static final float CUSTOMUI$THUMB_WIDTH = 4.0f;
    @Unique
    private static final float CUSTOMUI$SELECT_RADIUS = 5.0f;

    protected CustomSelectionListMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "renderSelection", at = @At("HEAD"), cancellable = true)
    private void customui$drawGlassSelection(
            GuiGraphics graphics, int top, int width, int height, int outerColor, int innerColor, CallbackInfo ci
    ) {
        if (!CustomUITheme.isGlassMenuScreen(Minecraft.getInstance().screen)) {
            return;
        }
        int left = this.getX() + (this.width - width) / 2;
        LiquidGlassRenderer.drawCaptured(
                graphics,
                left, top - 2.0f,
                width, height + 4.0f,
                CUSTOMUI$SELECT_RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                0.35f,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                0.65f
        );
        ci.cancel();
    }

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassScrollbar(
            GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height
    ) {
        if (!CustomUITheme.isGlassMenuScreen(Minecraft.getInstance().screen)) {
            graphics.blitSprite(sprite, x, y, width, height);
            return;
        }

        String path = sprite.getPath();
        if (path.endsWith("scroller_background")) {
            float cx = x + (width - CUSTOMUI$TRACK_WIDTH) * 0.5f;
            GlassTextures.LIST_SCROLL_TRACK.draw(graphics, 0, 0, cx, y, CUSTOMUI$TRACK_WIDTH, height, 0);
        } else if (path.endsWith("scroller")) {
            float cx = x + (width - CUSTOMUI$THUMB_WIDTH) * 0.5f;
            GlassTextures.LIST_SCROLL_THUMB.draw(graphics, 0, 0, cx, y, CUSTOMUI$THUMB_WIDTH, height, 0);
        } else {
            graphics.blitSprite(sprite, x, y, width, height);
        }
    }
}
