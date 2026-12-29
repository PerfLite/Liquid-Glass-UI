package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.lang.reflect.Field;

@OnlyIn(Dist.CLIENT)
public class CustomHorseInventoryScreen extends AbstractContainerScreen<HorseInventoryMenu> {

    private static final int PANEL_PADDING = 4;
    private static final int PLAYER_INV_SLOTS = 36;

    private static final int PREVIEW_X = 26;
    private static final int PREVIEW_Y = 18;
    private static final int PREVIEW_W = 52;
    private static final int PREVIEW_H = 52;
    private static final int PREVIEW_SCALE = 17;
    private static final float PREVIEW_Y_OFFSET = 0.25f;

    private static final int TITLE_COLOR = 0xFFCCCCCC;
    private static final int INV_LABEL_COLOR = 0xFF999999;

    private static final SDFRectTexture PREVIEW_BOX = SDFRectTexture.of(0x14FFFFFF)
            .setBorderColor(0x2EFFFFFF).setRadius(6).setStroke(0.75f);

    private final AbstractHorse horse;

    public CustomHorseInventoryScreen(HorseInventoryMenu menu, Inventory inventory, Component title, AbstractHorse horse) {
        super(menu, inventory, title);
        this.horse = horse;
    }

    /**
     * Extracts the backing {@link AbstractHorse} from a vanilla {@link HorseInventoryScreen}.
     */
    public static AbstractHorse extractHorse(HorseInventoryScreen vanillaScreen) {
        for (Field field : HorseInventoryScreen.class.getDeclaredFields()) {
            if (AbstractHorse.class.isAssignableFrom(field.getType())) {
                try {
                    field.setAccessible(true);
                    return (AbstractHorse) field.get(vanillaScreen);
                } catch (IllegalAccessException ignored) {
                }
            }
        }
        return null;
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

        int horseSlotCount = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < horseSlotCount, partialTick
            );
        }

        // 3D entity preview card
        PREVIEW_BOX.draw(graphics, mouseX, mouseY, leftPos + PREVIEW_X, topPos + PREVIEW_Y, PREVIEW_W, PREVIEW_H, partialTick);
        if (horse != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    graphics,
                    leftPos + PREVIEW_X, topPos + PREVIEW_Y,
                    leftPos + PREVIEW_X + PREVIEW_W, topPos + PREVIEW_Y + PREVIEW_H,
                    PREVIEW_SCALE, PREVIEW_Y_OFFSET,
                    mouseX, mouseY,
                    horse
            );
        }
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
