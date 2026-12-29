package com.CustomUI.ui;

import com.CustomUI.ClientSetup;
import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class CustomBrewingScreen extends BrewingStandScreen {

    private static final int PANEL_PADDING = 4;
    private static final int BREWING_SLOT_COUNT = 5;
    private static final int MAX_FUEL = 20;
    private static final float MAX_BREW_TICKS = 400.0f;

    // Fuel bar positioned directly beneath the Blaze Powder slot (17, 17)
    private static final float FUEL_BAR_X = 16.5f;
    private static final float FUEL_BAR_Y = 37.5f;
    private static final float FUEL_BAR_W = 17.0f;
    private static final float FUEL_BAR_H = 2.6f;

    // Vertical brewing stream centered between Ingredient (79, 17) and Center Bottle (79, 58)
    private static final float STREAM_CENTER_X = 87.0f;
    private static final float STREAM_TOP_Y = 36.5f;
    private static final float STREAM_HEIGHT = 18.5f;
    private static final float STREAM_WIDTH = 2.4f;

    // SDF Bubble parameters
    private static final float MODE_BUBBLE = 2.0f;
    private static final float BUBBLE_QUAD_SIZE = 10.0f;
    private static final float BUBBLE_STROKE = 0.75f;
    private static final float[] BUBBLE_OFFSET_X = { -5.5f, 5.2f, -7.8f, 7.4f, -4.0f, 4.4f, -6.8f, 6.2f };
    private static final float[] BUBBLE_RADIUS = { 1.3f, 1.8f, 1.1f, 1.5f, 1.6f, 1.2f, 1.4f, 1.7f };
    private static final float[] BUBBLE_SPEED = { 0.34f, 0.28f, 0.42f, 0.31f, 0.38f, 0.45f, 0.26f, 0.36f };
    private static final float[] BUBBLE_PHASE = { 0.00f, 0.17f, 0.33f, 0.51f, 0.64f, 0.78f, 0.89f, 0.41f };

    private static final SDFRectTexture TRACK_TEX = SDFRectTexture.of(0x24FFFFFF).setRadius(1.3f);
    private static final SDFRectTexture FUEL_GLOW_TEX = SDFRectTexture.of(0x45FF8C2B).setRadius(2.5f);
    private static final SDFRectTexture FUEL_FILL_TEX = SDFRectTexture.of(0xFFFFA938).setRadius(1.3f);
    private static final SDFRectTexture STREAM_GLOW_TEX = SDFRectTexture.of(0x4556C2FF).setRadius(2.5f);
    private static final SDFRectTexture STREAM_FILL_TEX = SDFRectTexture.of(0xFF56D1FF).setRadius(1.2f);

    private static final int TITLE_COLOR = 0xFFCCCCCC;
    private static final int INV_LABEL_COLOR = 0xFF999999;

    public CustomBrewingScreen(BrewingStandMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, CustomUITheme.DIM_BG);
        renderBg(graphics, partialTick, mouseX, mouseY);
    }

    @Override
    protected void renderMenuBackground(GuiGraphics graphics) {
        // Custom frosted glass panel replaces the vanilla tiled background
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        CustomUITheme.PANEL.draw(
                graphics, mouseX, mouseY,
                leftPos - PANEL_PADDING, topPos - PANEL_PADDING,
                imageWidth + PANEL_PADDING * 2, imageHeight + PANEL_PADDING * 2,
                partialTick
        );

        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < BREWING_SLOT_COUNT, partialTick
            );
        }

        // Fuel capsule directly beneath the Blaze Powder slot
        float fuelFrac = Math.clamp(menu.getFuel() / (float) MAX_FUEL, 0.0f, 1.0f);
        float fuelX = leftPos + FUEL_BAR_X;
        float fuelY = topPos + FUEL_BAR_Y;
        TRACK_TEX.draw(graphics, mouseX, mouseY, fuelX, fuelY, FUEL_BAR_W, FUEL_BAR_H, partialTick);
        if (fuelFrac > 0.0f) {
            float fillW = Math.max(2.5f, FUEL_BAR_W * fuelFrac);
            FUEL_GLOW_TEX.draw(graphics, mouseX, mouseY, fuelX - 1.0f, fuelY - 1.0f, fillW + 2.0f, FUEL_BAR_H + 2.0f, partialTick);
            FUEL_FILL_TEX.draw(graphics, mouseX, mouseY, fuelX, fuelY, fillW, FUEL_BAR_H, partialTick);
        }

        // Vertical brewing stream directly between Ingredient and Center Bottle
        int brewTicks = menu.getBrewingTicks();
        float streamX = leftPos + STREAM_CENTER_X - STREAM_WIDTH * 0.5f;
        float streamY = topPos + STREAM_TOP_Y;
        TRACK_TEX.draw(graphics, mouseX, mouseY, streamX, streamY, STREAM_WIDTH, STREAM_HEIGHT, partialTick);

        if (brewTicks > 0) {
            float progress = Math.clamp(1.0f - (brewTicks / MAX_BREW_TICKS), 0.0f, 1.0f);
            float fillH = Math.max(2.5f, STREAM_HEIGHT * progress);
            STREAM_GLOW_TEX.draw(graphics, mouseX, mouseY, streamX - 1.0f, streamY - 1.0f, STREAM_WIDTH + 2.0f, fillH + 2.0f, partialTick);
            STREAM_FILL_TEX.draw(graphics, mouseX, mouseY, streamX, streamY, STREAM_WIDTH, fillH, partialTick);

            // Animated rising SDF bubbles flanking the vertical stream
            drawBubbles(graphics, leftPos + STREAM_CENTER_X, streamY, STREAM_HEIGHT);
        }
    }

    private static void drawBubbles(GuiGraphics graphics, float centerX, float topY, float height) {
        var shader = ClientSetup.furnaceFxShader;
        if (shader == null) {
            return;
        }

        float timeSec = System.nanoTime() / 1_000_000_000.0f;
        graphics.flush();

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> shader);

        var uSize = shader.getUniform("U_Size");
        if (uSize != null) uSize.set(BUBBLE_QUAD_SIZE, BUBBLE_QUAD_SIZE);
        var uMode = shader.getUniform("U_Mode");
        if (uMode != null) uMode.set(MODE_BUBBLE);
        var uProgress = shader.getUniform("U_Progress");
        if (uProgress != null) uProgress.set(1.0f);
        var uParam2 = shader.getUniform("U_Param2");
        if (uParam2 != null) uParam2.set(BUBBLE_STROKE);

        var uPulse = shader.getUniform("U_Pulse");
        var uParam1 = shader.getUniform("U_Param1");
        Matrix4f pose = graphics.pose().last().pose();

        for (int i = 0; i < BUBBLE_OFFSET_X.length; i++) {
            float cycle = (timeSec * BUBBLE_SPEED[i] + BUBBLE_PHASE[i]) % 1.0f;
            float yFrac = 1.0f - cycle; // Rise from bottom to top
            float alpha = (float) Math.sin(yFrac * Math.PI) * 0.85f;
            if (alpha <= 0.02f) {
                continue;
            }

            float bx = centerX + BUBBLE_OFFSET_X[i] + (float) Math.sin(timeSec * 2.4f + i) * 0.8f;
            float by = topY + yFrac * height;
            float qx = bx - BUBBLE_QUAD_SIZE * 0.5f;
            float qy = by - BUBBLE_QUAD_SIZE * 0.5f;

            if (uPulse != null) uPulse.set(alpha);
            if (uParam1 != null) uParam1.set(BUBBLE_RADIUS[i]);

            var buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            buffer.addVertex(pose, qx, qy + BUBBLE_QUAD_SIZE, 0.0f).setUv(0.0f, 1.0f).setColor(255, 255, 255, 255);
            buffer.addVertex(pose, qx + BUBBLE_QUAD_SIZE, qy + BUBBLE_QUAD_SIZE, 0.0f).setUv(1.0f, 1.0f).setColor(255, 255, 255, 255);
            buffer.addVertex(pose, qx + BUBBLE_QUAD_SIZE, qy, 0.0f).setUv(1.0f, 0.0f).setColor(255, 255, 255, 255);
            buffer.addVertex(pose, qx, qy, 0.0f).setUv(0.0f, 0.0f).setColor(255, 255, 255, 255);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, TITLE_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, INV_LABEL_COLOR, false);
    }
}
