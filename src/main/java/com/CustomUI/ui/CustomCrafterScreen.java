package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomCrafterScreen extends CrafterScreen {

    private static final int PANEL_PADDING = 4;
    private static final int GRID_SLOT_COUNT = 9;
    private static final int RESULT_SLOT_INDEX = 45;

    private static final int ARROW_OFFSET_X = 104;
    private static final int ARROW_OFFSET_Y = 39;

    private static final int TITLE_COLOR = 0xFFCCCCCC;
    private static final int INV_LABEL_COLOR = 0xFF999999;
    private static final int ARROW_IDLE_COLOR = 0xFFCCCCCC;
    private static final int ARROW_POWERED_COLOR = 0xFFFF5555;
    private static final int DISABLED_CROSS_COLOR = 0x99FF6666;

    private static final SDFRectTexture DISABLED_SLOT = SDFRectTexture.of(0x30381418)
            .setBorderColor(0x55FF6666).setRadius(CustomUITheme.SLOT_RADIUS).setStroke(0.75f);

    public CustomCrafterScreen(CrafterMenu menu, Inventory inventory, Component title) {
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
            Slot slot = menu.slots.get(i);
            int sx = leftPos + slot.x - 1;
            int sy = topPos + slot.y - 1;
            if (i < GRID_SLOT_COUNT && menu.isSlotDisabled(i)) {
                DISABLED_SLOT.draw(graphics, mouseX, mouseY, sx + 0.5f, sy + 0.5f, CustomUITheme.SLOT_SIZE - 1.0f, CustomUITheme.SLOT_SIZE - 1.0f, partialTick);
                String cross = "×";
                graphics.drawString(font, cross, sx + (CustomUITheme.SLOT_SIZE - font.width(cross)) / 2, sy + 5, DISABLED_CROSS_COLOR, false);
            } else {
                boolean isContainerSlot = i < GRID_SLOT_COUNT || i == RESULT_SLOT_INDEX;
                CustomUITheme.drawSlot(
                        graphics, mouseX, mouseY,
                        sx, sy,
                        CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                        slot.hasItem(), isContainerSlot, partialTick
                );
            }
        }

        // Redstone-powered arrow between 3x3 crafting grid and result slot
        int arrowColor = menu.isPowered() ? ARROW_POWERED_COLOR : ARROW_IDLE_COLOR;
        graphics.drawString(font, "→", leftPos + ARROW_OFFSET_X, topPos + ARROW_OFFSET_Y, arrowColor, false);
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
