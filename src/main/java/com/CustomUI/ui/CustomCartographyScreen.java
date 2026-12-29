package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CartographyTableScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomCartographyScreen extends CartographyTableScreen {

    private static final SDFRectTexture PREVIEW_BOX = SDFRectTexture.of(0x44000000)
            .setRadius(6).setBorderColor(0x30FFFFFF).setStroke(0.8f);

    public CustomCartographyScreen(CartographyTableMenu menu, Inventory inventory, Component title) {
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

        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < 3, partialTick
            );
        }

        // Знак "+" между слотами карты и материала
        graphics.drawString(font, "+", leftPos + 20, topPos + 37, 0xFFAAAAAA, false);

        // Карточка превью карты
        int mapX = leftPos + 54;
        int mapY = topPos + 14;
        int mapSize = 60;
        PREVIEW_BOX.draw(graphics, mouseX, mouseY, mapX, mapY, mapSize, mapSize, partialTick);

        ItemStack mapStack = menu.getSlot(0).getItem();
        if (!mapStack.isEmpty() && minecraft != null && minecraft.level != null) {
            MapId mapId = mapStack.get(DataComponents.MAP_ID);
            MapItemSavedData data = mapId != null ? MapItem.getSavedData(mapId, minecraft.level) : null;
            if (data != null) {
                graphics.pose().pushPose();
                graphics.pose().translate(mapX + 3, mapY + 3, 1.0F);
                float scale = (mapSize - 6) / 128.0F;
                graphics.pose().scale(scale, scale, 1.0F);
                minecraft.gameRenderer.getMapRenderer().render(graphics.pose(), graphics.bufferSource(), mapId, data, true, 15728880);
                graphics.flush();
                graphics.pose().popPose();
            }
        }

        // Стрелка к результату
        boolean invalid = (menu.getSlot(0).hasItem() && menu.getSlot(1).hasItem()) && !menu.getSlot(2).hasItem();
        graphics.drawString(font, invalid ? "×" : "→", leftPos + 125, topPos + 43, invalid ? 0xFFFF5555 : 0xFFCCCCCC, false);
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, 18, 18, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFCCCCCC, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF999999, false);
    }
}
