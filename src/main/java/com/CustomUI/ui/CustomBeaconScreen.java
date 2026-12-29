package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomBeaconScreen extends BeaconScreen {

    private static final int PANEL_PADDING = 4;
    private static final int PAYMENT_SLOT_COUNT = 1;

    private static final int PRIMARY_CARD_X = 8;
    private static final int PRIMARY_CARD_Y = 8;
    private static final int PRIMARY_CARD_W = 104;
    private static final int PRIMARY_CARD_H = 98;

    private static final int SECONDARY_CARD_X = 118;
    private static final int SECONDARY_CARD_Y = 8;
    private static final int SECONDARY_CARD_W = 104;
    private static final int SECONDARY_CARD_H = 98;

    private static final int PAYMENT_ICONS_X = 28;
    private static final int PAYMENT_ICONS_Y = 109;
    private static final int PAYMENT_ICON_STEP = 20;

    private static final SDFRectTexture POWER_CARD = SDFRectTexture.of(0x14FFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(6).setStroke(0.6f);

    private static final ItemStack[] PAYMENT_ITEMS = {
            new ItemStack(Items.NETHERITE_INGOT),
            new ItemStack(Items.EMERALD),
            new ItemStack(Items.DIAMOND),
            new ItemStack(Items.GOLD_INGOT),
            new ItemStack(Items.IRON_INGOT)
    };

    public CustomBeaconScreen(BeaconMenu menu, Inventory inventory, Component title) {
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

        // Translucent cards behind primary & secondary power selectors
        POWER_CARD.draw(graphics, mouseX, mouseY, leftPos + PRIMARY_CARD_X, topPos + PRIMARY_CARD_Y, PRIMARY_CARD_W, PRIMARY_CARD_H, partialTick);
        POWER_CARD.draw(graphics, mouseX, mouseY, leftPos + SECONDARY_CARD_X, topPos + SECONDARY_CARD_Y, SECONDARY_CARD_W, SECONDARY_CARD_H, partialTick);

        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < PAYMENT_SLOT_COUNT, partialTick
            );
        }

        // Accepted payment material icons along the bottom-left bar (clear of the payment slot at x=136)
        for (int i = 0; i < PAYMENT_ITEMS.length; i++) {
            graphics.renderItem(PAYMENT_ITEMS[i], leftPos + PAYMENT_ICONS_X + i * PAYMENT_ICON_STEP, topPos + PAYMENT_ICONS_Y);
        }
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE, partialTick);
    }
}
