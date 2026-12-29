package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomHotbarRenderer {

    public static final int SLOT_SIZE = 20;
    public static final int SLOTS = 9;
    public static final int PADDING = 1;
    public static final int PADDING_X = 3;
    public static final int HOTBAR_WIDTH = SLOTS * SLOT_SIZE + PADDING_X * 2;
    public static final int HOTBAR_HEIGHT = SLOT_SIZE + PADDING * 2;

    public static final float HOTBAR_RADIUS = 6.0f;
    public static final float HOTBAR_BLUR_RADIUS = 8.0f;
    public static final int OFFHAND_GAP = 6;

    private static final SDFRectTexture HOTBAR_BG_FALLBACK = SDFRectTexture.of(0xD816161A)
            .setRadius(HOTBAR_RADIUS).setBorderColor(0x66FFFFFF).setStroke(1.2f);
    private static final SDFRectTexture SLOT_BG = SDFRectTexture.of(0x48000000)
            .setRadius(5).setBorderColor(0x28FFFFFF).setStroke(0.5f);
    private static final SDFRectTexture SLOT_SELECTED = SDFRectTexture.of(0x38FFFFFF)
            .setRadius(5).setBorderColor(0xFFFFFFFF).setStroke(1.5f);

    private static long lastFrameTimeNs = 0L;
    private static float smoothSelectedX = -1.0f;

    public static void render(GuiGraphics graphics, float partialTick) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null) return;

        long nowNs = System.nanoTime();
        float dt = lastFrameTimeNs == 0L ? 0.016f : Math.min((nowNs - lastFrameTimeNs) / 1_000_000_000.0f, 0.1f);
        lastFrameTimeNs = nowNs;

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        int slotSize = SLOT_SIZE;
        int slots = SLOTS;
        int padding = PADDING;
        int hotbarW = HOTBAR_WIDTH;
        int hotbarH = HOTBAR_HEIGHT;
        int x = (screenW - hotbarW) / 2;
        int y = screenH - hotbarH;

        float targetSelX = x + PADDING_X + player.getInventory().selected * slotSize;
        if (smoothSelectedX < 0.0f) {
            smoothSelectedX = targetSelX;
        } else {
            smoothSelectedX += (targetSelX - smoothSelectedX) * Math.min(1.0f, dt * 18.0f);
        }

        // Capture and blur backdrop once for both main hotbar and offhand slot
        boolean blurred = LiquidGlassRenderer.captureAndBlur(graphics, partialTick, HOTBAR_BLUR_RADIUS);

        // Hotbar frosted glass background
        drawHotbarPanel(graphics, blurred, x, y, hotbarW, hotbarH, partialTick);

        // Slots
        for (int i = 0; i < slots; i++) {
            int slotX = x + PADDING_X + i * slotSize;
            int slotY = y + padding;
            boolean hasItem = !player.getInventory().getItem(i).isEmpty();
            CustomUITheme.drawHotbarSlot(graphics, slotX, slotY, slotSize, hasItem, partialTick);
        }

        // Smooth selected slot indicator
        SLOT_SELECTED.draw(graphics, 0, 0, smoothSelectedX, y + padding, slotSize, slotSize, partialTick);

        // Items
        for (int i = 0; i < slots; i++) {
            int slotX = x + PADDING_X + i * slotSize;
            int slotY = y + padding;
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                graphics.renderItem(stack, slotX + 2, slotY + 2);
                graphics.renderItemDecorations(mc.font, stack, slotX + 2, slotY + 2);
            }
        }

        // Offhand slot (left of hotbar, only when non-empty)
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty()) {
            int offX = x - hotbarH - OFFHAND_GAP;
            drawHotbarPanel(graphics, blurred, offX, y, hotbarH, hotbarH, partialTick);
            CustomUITheme.drawHotbarSlot(graphics, offX + padding, y + padding, slotSize, true, partialTick);
            graphics.renderItem(offhand, offX + padding + 2, y + padding + 2);
            graphics.renderItemDecorations(mc.font, offhand, offX + padding + 2, y + padding + 2);
        }
    }

    private static void drawHotbarPanel(
            GuiGraphics graphics, boolean blurred,
            float x, float y, float width, float height, float partialTick
    ) {
        if (blurred) {
            LiquidGlassRenderer.drawCaptured(
                    graphics, x, y, width, height,
                    HOTBAR_RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                    LiquidGlassRenderer.DEFAULT_TINT_R,
                    LiquidGlassRenderer.DEFAULT_TINT_G,
                    LiquidGlassRenderer.DEFAULT_TINT_B,
                    LiquidGlassRenderer.DEFAULT_TINT_A,
                    LiquidGlassRenderer.DEFAULT_BORDER_R,
                    LiquidGlassRenderer.DEFAULT_BORDER_G,
                    LiquidGlassRenderer.DEFAULT_BORDER_B,
                    LiquidGlassRenderer.DEFAULT_BORDER_A
            );
        } else {
            HOTBAR_BG_FALLBACK.draw(graphics, 0, 0, x, y, width, height, partialTick);
        }
    }
}
