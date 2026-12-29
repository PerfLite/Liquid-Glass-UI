package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomChestScreen extends AbstractContainerScreen<ChestMenu> {

    private static final IGuiTexture PANEL = SDFRectTexture.of(0xE016161A)
        .setRadius(10).setBorderColor(0x66FFFFFF).setStroke(1.2f);
    private static final IGuiTexture SLOT = SDFRectTexture.of(0x55000000)
        .setBorderColor(0x38FFFFFF).setRadius(4).setStroke(0.6f);
    private static final IGuiTexture SLOT_INV = SDFRectTexture.of(0x38000000)
        .setBorderColor(0x28FFFFFF).setRadius(4).setStroke(0.5f);

    public CustomChestScreen(ChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageHeight = 114 + menu.getRowCount() * 18;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x55000000);
        renderBg(graphics, partialTick, mouseX, mouseY);
    }

    @Override
    protected void renderMenuBackground(GuiGraphics graphics) {
        // Не рисуем стандартный сетчатый фон — у нас своя панель
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        CustomUITheme.PANEL.draw(graphics, mouseX, mouseY, leftPos - 4, topPos - 4, imageWidth + 8, imageHeight + 8, partialTick);

        var rows = menu.getRowCount();
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < rows * 9, partialTick
            );
        }
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, net.minecraft.world.inventory.Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, 18, 18, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFCCCCCC, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF999999, false);
    }
}
