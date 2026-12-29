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
        CustomUITheme.PANEL.draw(graphics, mouseX, mouseY, leftPos - 4, topPos - 4, imageWidth + 8, imageHeight + 8, partialTick);

        // Поле ввода имени предмета
        INPUT_BG.draw(graphics, mouseX, mouseY, leftPos + 59, topPos + 20, 110, 16, partialTick);

        // Слоты (0..2 — наковальня, 3..38 — инвентарь игрока)
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < 3, partialTick
            );
        }

        // Знак "+" между входными слотами
        graphics.drawString(font, "+", leftPos + 53, topPos + 51, 0xFFAAAAAA, false);

        // Стрелка к результату (красная если рецепт невалидный)
        boolean invalid = (menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem()) && !menu.getSlot(2).hasItem();
        graphics.drawString(font, invalid ? "×" : "→", leftPos + 106, topPos + 51, invalid ? 0xFFFF5555 : 0xFFCCCCCC, false);
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, 18, 18, partialTick);
    }
}
