package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomAnvilScreen extends AnvilScreen {

    private static final int PANEL_PADDING = 4;
    private static final int INPUT_OFFSET_X = 59;
    private static final int INPUT_OFFSET_Y = 20;
    private static final int INPUT_WIDTH = 110;
    private static final int INPUT_HEIGHT = 16;
    private static final int PLUS_OFFSET_X = 53;
    private static final int PLUS_OFFSET_Y = 51;
    private static final int ARROW_OFFSET_X = 106;
    private static final int ARROW_OFFSET_Y = 51;
    private static final int SYMBOL_COLOR = 0xFFAAAAAA;
    private static final int ARROW_VALID_COLOR = 0xFFCCCCCC;
    private static final int ARROW_INVALID_COLOR = 0xFFFF5555;

    private static final SDFRectTexture INPUT_BG = SDFRectTexture.of(0x66000000)
            .setRadius(5).setBorderColor(0x44FFFFFF).setStroke(0.8f);

    public CustomAnvilScreen(AnvilMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, CustomUITheme.DIM_BG);
        renderBg(graphics, partialTick, mouseX, mouseY);
    }

    @Override
    protected void renderMenuBackground(GuiGraphics graphics) {
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        CustomUITheme.PANEL.draw(
                graphics, mouseX, mouseY,
                leftPos - PANEL_PADDING, topPos - PANEL_PADDING,
                imageWidth + PANEL_PADDING * 2, imageHeight + PANEL_PADDING * 2,
                partialTick
        );

        // Item rename input box background
        INPUT_BG.draw(graphics, mouseX, mouseY, leftPos + INPUT_OFFSET_X, topPos + INPUT_OFFSET_Y, INPUT_WIDTH, INPUT_HEIGHT, partialTick);

        // Slots (0..2 anvil, 3..38 player inventory)
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < 3, partialTick
            );
        }

        // "+" sign between input slots
        graphics.drawString(font, "+", leftPos + PLUS_OFFSET_X, topPos + PLUS_OFFSET_Y, SYMBOL_COLOR, false);

        // Arrow to output slot (red cross when recipe is invalid)
        boolean invalid = (menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem()) && !menu.getSlot(2).hasItem();
        graphics.drawString(font, invalid ? "×" : "→", leftPos + ARROW_OFFSET_X, topPos + ARROW_OFFSET_Y, invalid ? ARROW_INVALID_COLOR : ARROW_VALID_COLOR, false);
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE, partialTick);
    }
}
