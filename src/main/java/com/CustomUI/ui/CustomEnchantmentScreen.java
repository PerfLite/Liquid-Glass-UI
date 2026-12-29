package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomEnchantmentScreen extends EnchantmentScreen {

    private static final SDFRectTexture CARD_EMPTY = SDFRectTexture.of(0x33000000)
            .setRadius(5).setBorderColor(0x20FFFFFF).setStroke(0.5f);
    private static final SDFRectTexture CARD_READY = SDFRectTexture.of(0x551A1C24)
            .setRadius(5).setBorderColor(0x44FFFFFF).setStroke(0.8f);
    private static final SDFRectTexture CARD_HOVER = SDFRectTexture.of(0x66263040)
            .setRadius(5).setBorderColor(0xAA34D399).setStroke(1.0f);
    private static final SDFRectTexture CARD_LOCKED = SDFRectTexture.of(0x441A1214)
            .setRadius(5).setBorderColor(0x33FF5555).setStroke(0.6f);

    public CustomEnchantmentScreen(EnchantmentMenu menu, Inventory inventory, Component title) {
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

        // Slots (0 item, 1 lapis lazuli, 2..37 player inventory)
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < 2, partialTick
            );
        }

        // 3 enchantment option cards on the right
        int lapis = menu.getGoldCount();
        int playerLvl = minecraft != null && minecraft.player != null ? minecraft.player.experienceLevel : 0;
        boolean creative = minecraft != null && minecraft.player != null && minecraft.player.getAbilities().instabuild;

        EnchantmentNames.getInstance().initSeed((long) menu.getEnchantmentSeed());

        for (int j = 0; j < 3; j++) {
            int bx = leftPos + 60;
            int by = topPos + 14 + 19 * j;
            int bw = 108;
            int bh = 18;

            int cost = menu.costs[j];
            if (cost == 0) {
                CARD_EMPTY.draw(graphics, mouseX, mouseY, bx, by, bw, bh, partialTick);
                continue;
            }

            boolean canAfford = creative || (lapis >= j + 1 && playerLvl >= cost);
            boolean hovered = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;

            var cardTex = !canAfford ? CARD_LOCKED : (hovered ? CARD_HOVER : CARD_READY);
            cardTex.draw(graphics, mouseX, mouseY, bx, by, bw, bh, partialTick);

            String lvlText = String.valueOf(cost);
            int lvlWidth = font.width(lvlText);
            int maxTextW = bw - lvlWidth - 12;

            FormattedText runeText = EnchantmentNames.getInstance().getRandomName(font, maxTextW);
            int runeColor = !canAfford ? 0xFF6B5B5E : (hovered ? 0xFFFFFFFF : 0xFFB8B8C8);
            graphics.drawWordWrap(font, runeText, bx + 5, by + 2, maxTextW, runeColor);

            int lvlColor = canAfford ? 0xFF80FF20 : 0xFFFF6666;
            graphics.drawString(font, lvlText, bx + bw - lvlWidth - 5, by + 5, lvlColor, true);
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
