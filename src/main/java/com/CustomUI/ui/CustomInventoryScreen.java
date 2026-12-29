package com.CustomUI.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomInventoryScreen extends InventoryScreen {

    private static final int PANEL_PADDING = 4;
    private static final int PLAYER_PREVIEW_X1 = 26;
    private static final int PLAYER_PREVIEW_Y1 = 8;
    private static final int PLAYER_PREVIEW_X2 = 75;
    private static final int PLAYER_PREVIEW_Y2 = 78;
    private static final int PLAYER_PREVIEW_SCALE = 30;
    private static final float PLAYER_PREVIEW_Y_OFFSET = 0.0625f;

    public CustomInventoryScreen(Player player) {
        super(player);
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
            Slot slot = menu.slots.get(i);
            boolean isEquipmentOrCraft = i < 9 || i == 45;
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), isEquipmentOrCraft, partialTick
            );
        }

        if (minecraft != null && minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    graphics,
                    leftPos + PLAYER_PREVIEW_X1, topPos + PLAYER_PREVIEW_Y1,
                    leftPos + PLAYER_PREVIEW_X2, topPos + PLAYER_PREVIEW_Y2,
                    PLAYER_PREVIEW_SCALE,
                    PLAYER_PREVIEW_Y_OFFSET,
                    mouseX, mouseY,
                    minecraft.player
            );
        }
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // Omit vanilla labels that overlap slots in our compact layout
    }
}
