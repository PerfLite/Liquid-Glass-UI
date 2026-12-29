package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomSmithingScreen extends SmithingScreen {

    private static final SDFRectTexture PREVIEW_BOX = SDFRectTexture.of(0x44000000)
            .setRadius(6).setBorderColor(0x28FFFFFF).setStroke(0.6f);

    private ArmorStand previewStand;
    private ItemStack lastPreviewStack = ItemStack.EMPTY;

    public CustomSmithingScreen(SmithingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
    }

    @Override
    protected void subInit() {
        super.subInit();
        if (minecraft != null && minecraft.level != null) {
            previewStand = new ArmorStand(minecraft.level, 0.0, 0.0, 0.0);
            previewStand.setNoBasePlate(true);
            previewStand.setShowArms(true);
        }
    }

    private void updateArmorPreview() {
        if (previewStand == null) return;
        ItemStack result = menu.getSlot(3).getItem();
        if (ItemStack.matches(result, lastPreviewStack)) return;
        lastPreviewStack = result.copy();

        for (EquipmentSlot eq : EquipmentSlot.values()) {
            previewStand.setItemSlot(eq, ItemStack.EMPTY);
        }
        if (!result.isEmpty()) {
            if (result.getItem() instanceof ArmorItem armor) {
                previewStand.setItemSlot(armor.getEquipmentSlot(), result.copy());
            } else {
                previewStand.setItemSlot(EquipmentSlot.MAINHAND, result.copy());
            }
        }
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
                    slot.hasItem(), i < 4, partialTick
            );
        }

        // Arrow to output slot
        boolean invalid = (menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem()) && !menu.getSlot(3).hasItem();
        graphics.drawString(font, invalid ? "×" : "→", leftPos + 75, topPos + 52, invalid ? 0xFFFF5555 : 0xFFCCCCCC, false);

        // 3D armor stand preview on the right
        PREVIEW_BOX.draw(graphics, mouseX, mouseY, leftPos + 122, topPos + 14, 46, 62, partialTick);
        updateArmorPreview();
        if (previewStand != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    graphics,
                    leftPos + 122, topPos + 14,
                    leftPos + 168, topPos + 76,
                    24, 0.0625f, mouseX, mouseY, previewStand
            );
        }
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFCCCCCC, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF999999, false);
    }
}
