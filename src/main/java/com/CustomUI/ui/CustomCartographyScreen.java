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

    private static final int PANEL_PADDING = 4;
    private static final int PLUS_OFFSET_X = 20;
    private static final int PLUS_OFFSET_Y = 37;
    private static final int MAP_OFFSET_X = 54;
    private static final int MAP_OFFSET_Y = 14;
    private static final int MAP_PREVIEW_SIZE = 60;
    private static final int MAP_PREVIEW_PAD = 3;
    private static final int ARROW_OFFSET_X = 125;
    private static final int ARROW_OFFSET_Y = 43;
    private static final int TITLE_COLOR = 0xFFCCCCCC;
    private static final int INV_LABEL_COLOR = 0xFF999999;
    private static final int SYMBOL_COLOR = 0xFFAAAAAA;
    private static final int ARROW_INVALID_COLOR = 0xFFFF5555;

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
                    slot.hasItem(), i < 3, partialTick
            );
        }

        // "+" sign between map and material slots
        graphics.drawString(font, "+", leftPos + PLUS_OFFSET_X, topPos + PLUS_OFFSET_Y, SYMBOL_COLOR, false);

        // Map preview card
        int mapX = leftPos + MAP_OFFSET_X;
        int mapY = topPos + MAP_OFFSET_Y;
        PREVIEW_BOX.draw(graphics, mouseX, mouseY, mapX, mapY, MAP_PREVIEW_SIZE, MAP_PREVIEW_SIZE, partialTick);

        ItemStack mapStack = menu.getSlot(0).getItem();
        if (!mapStack.isEmpty() && minecraft != null && minecraft.level != null) {
            MapId mapId = mapStack.get(DataComponents.MAP_ID);
            MapItemSavedData data = mapId != null ? MapItem.getSavedData(mapId, minecraft.level) : null;
            if (data != null) {
                graphics.pose().pushPose();
                graphics.pose().translate(mapX + MAP_PREVIEW_PAD, mapY + MAP_PREVIEW_PAD, 1.0F);
                float scale = (MAP_PREVIEW_SIZE - MAP_PREVIEW_PAD * 2) / 128.0F;
                graphics.pose().scale(scale, scale, 1.0F);
                minecraft.gameRenderer.getMapRenderer().render(graphics.pose(), graphics.bufferSource(), mapId, data, true, 15728880);
                graphics.flush();
                graphics.pose().popPose();
            }
        }

        // Arrow to output slot
        boolean invalid = (menu.getSlot(0).hasItem() && menu.getSlot(1).hasItem()) && !menu.getSlot(2).hasItem();
        graphics.drawString(font, invalid ? "×" : "→", leftPos + ARROW_OFFSET_X, topPos + ARROW_OFFSET_Y, invalid ? ARROW_INVALID_COLOR : TITLE_COLOR, false);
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
