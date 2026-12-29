package com.CustomUI.mixin;

import com.CustomUI.ui.GlassTextures;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.StateSwitchingButton;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StateSwitchingButton.class)
public abstract class CustomStateButtonMixin {

    @Unique
    private static final float CUSTOMUI$RADIUS = 4.5f;
    @Unique
    private static final ItemStack CUSTOMUI$CRAFT_ICON = new ItemStack(Items.CRAFTING_TABLE);
    @Unique
    private static final ItemStack CUSTOMUI$FURNACE_ICON = new ItemStack(Items.FURNACE);
    @Unique
    private static final int CUSTOMUI$TEXT_COLOR = 0xFFEAEAEF;

    @Redirect(
        method = "renderWidget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private void customui$drawGlassStateButton(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
        String path = sprite.getPath();
        if (path.startsWith("recipe_book/")) {
            var font = Minecraft.getInstance().font;
            if (path.contains("page_forward") || path.contains("page_backward")) {
                boolean forward = path.contains("page_forward");
                LiquidGlassRenderer.drawCaptured(
                        graphics,
                        x, y + 1.0f, width, height - 2.0f,
                        CUSTOMUI$RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                        LiquidGlassRenderer.DEFAULT_TINT_R,
                        LiquidGlassRenderer.DEFAULT_TINT_G,
                        LiquidGlassRenderer.DEFAULT_TINT_B,
                        LiquidGlassRenderer.DEFAULT_TINT_A,
                        LiquidGlassRenderer.DEFAULT_BORDER_R,
                        LiquidGlassRenderer.DEFAULT_BORDER_G,
                        LiquidGlassRenderer.DEFAULT_BORDER_B,
                        0.40f
                );
                String arrow = forward ? ">" : "<";
                graphics.drawString(
                        font, arrow,
                        x + (width - font.width(arrow)) / 2,
                        y + (height - font.lineHeight) / 2 + 1,
                        CUSTOMUI$TEXT_COLOR, false
                );
                return;
            }
            if (path.contains("filter_")) {
                boolean enabled = path.contains("enabled");
                var tex = enabled ? GlassTextures.FILTER_ON : GlassTextures.FILTER_OFF;
                tex.draw(graphics, 0, 0, x, y, width, height, 0);
                graphics.pose().pushPose();
                graphics.pose().translate(x + (width - 12.0f) * 0.5f, y + (height - 12.0f) * 0.5f, 0.0f);
                graphics.pose().scale(0.75f, 0.75f, 1.0f);
                ItemStack icon = path.contains("furnace_filter") ? CUSTOMUI$FURNACE_ICON : CUSTOMUI$CRAFT_ICON;
                graphics.renderFakeItem(icon, 0, 0);
                graphics.pose().popPose();
                return;
            }
        }
        graphics.blitSprite(sprite, x, y, width, height);
    }
}
