package com.CustomUI.ui;

import com.CustomUI.ClientSetup;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.AbstractFurnaceRecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class CustomFurnaceScreen extends AbstractFurnaceScreen<AbstractFurnaceMenu> {

    private static final ResourceLocation UNUSED_SPRITE =
            ResourceLocation.withDefaultNamespace("container/furnace/furnace");

    private static final int PANEL_PADDING = 4;
    private static final int PLAYER_INV_SLOTS = 36;
    private static final int TITLE_COLOR = 0xFFCCCCCC;
    private static final int INV_LABEL_COLOR = 0xFF999999;

    // SDF Flame quad geometry (centered between input slot and fuel slot)
    private static final float FLAME_CENTER_X = 64.0f;
    private static final float FLAME_CENTER_Y = 43.0f;
    private static final float FLAME_QUAD_SIZE = 20.0f;
    private static final float FLAME_BULB_RADIUS = 3.5f;
    private static final float FLAME_HEIGHT_SPAN = 7.4f;

    // SDF Progress ring quad geometry (centered between left column and result slot)
    private static final float RING_CENTER_X = 94.0f;
    private static final float RING_CENTER_Y = 43.0f;
    private static final float RING_QUAD_SIZE = 30.0f;
    private static final float RING_RADIUS = 10.0f;
    private static final float RING_THICKNESS = 1.7f;

    private static final float MODE_RING = 0.0f;
    private static final float MODE_FLAME = 1.0f;

    private static final int ARROW_IDLE_COLOR = 0xBBFFFFFF;
    private static final int ARROW_ACTIVE_COLOR = 0xFFFFE7B3;

    public CustomFurnaceScreen(
            AbstractFurnaceMenu menu,
            AbstractFurnaceRecipeBookComponent recipeBookComponent,
            Inventory inventory,
            Component title
    ) {
        super(menu, recipeBookComponent, inventory, title, UNUSED_SPRITE, UNUSED_SPRITE, UNUSED_SPRITE);
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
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

        int containerCount = menu.slots.size() - PLAYER_INV_SLOTS;
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < containerCount, partialTick
            );
        }

        float litProgress = Math.clamp(menu.getLitProgress(), 0.0f, 1.0f);
        float burnProgress = Math.clamp(menu.getBurnProgress(), 0.0f, 1.0f);
        float timeSec = System.nanoTime() / 1_000_000_000.0f;
        float pulse = 0.90f + 0.10f * (float) Math.sin(timeSec * 6.5f);

        float ringCx = leftPos + RING_CENTER_X;
        float ringCy = topPos + RING_CENTER_Y;

        drawSdfFx(
                graphics,
                leftPos + FLAME_CENTER_X - FLAME_QUAD_SIZE * 0.5f,
                topPos + FLAME_CENTER_Y - FLAME_QUAD_SIZE * 0.5f,
                FLAME_QUAD_SIZE, FLAME_QUAD_SIZE,
                MODE_FLAME, litProgress, pulse,
                FLAME_BULB_RADIUS, FLAME_HEIGHT_SPAN
        );

        drawSdfFx(
                graphics,
                ringCx - RING_QUAD_SIZE * 0.5f,
                ringCy - RING_QUAD_SIZE * 0.5f,
                RING_QUAD_SIZE, RING_QUAD_SIZE,
                MODE_RING, burnProgress, 1.0f,
                RING_RADIUS, RING_THICKNESS
        );

        // Centered arrow inside the progress ring
        String arrow = "→";
        int arrowW = font.width(arrow);
        int arrowColor = burnProgress > 0.0f ? ARROW_ACTIVE_COLOR : ARROW_IDLE_COLOR;
        graphics.drawString(
                font, arrow,
                Math.round(ringCx - arrowW / 2.0f),
                Math.round(ringCy - font.lineHeight / 2.0f),
                arrowColor, false
        );
    }

    private static void drawSdfFx(
            GuiGraphics graphics,
            float x, float y, float width, float height,
            float mode, float progress, float pulse,
            float param1, float param2
    ) {
        var shader = ClientSetup.furnaceFxShader;
        if (shader == null) {
            return;
        }

        graphics.flush();

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> shader);

        var uSize = shader.getUniform("U_Size");
        if (uSize != null) uSize.set(width, height);
        var uMode = shader.getUniform("U_Mode");
        if (uMode != null) uMode.set(mode);
        var uProgress = shader.getUniform("U_Progress");
        if (uProgress != null) uProgress.set(progress);
        var uPulse = shader.getUniform("U_Pulse");
        if (uPulse != null) uPulse.set(pulse);
        var uParam1 = shader.getUniform("U_Param1");
        if (uParam1 != null) uParam1.set(param1);
        var uParam2 = shader.getUniform("U_Param2");
        if (uParam2 != null) uParam2.set(param2);

        Matrix4f pose = graphics.pose().last().pose();
        var buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(pose, x, y + height, 0.0f).setUv(0.0f, 1.0f).setColor(255, 255, 255, 255);
        buffer.addVertex(pose, x + width, y + height, 0.0f).setUv(1.0f, 1.0f).setColor(255, 255, 255, 255);
        buffer.addVertex(pose, x + width, y, 0.0f).setUv(1.0f, 0.0f).setColor(255, 255, 255, 255);
        buffer.addVertex(pose, x, y, 0.0f).setUv(0.0f, 0.0f).setColor(255, 255, 255, 255);
        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, net.minecraft.world.inventory.Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, TITLE_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, INV_LABEL_COLOR, false);
    }
}
