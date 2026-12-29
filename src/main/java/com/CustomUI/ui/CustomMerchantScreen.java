package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CustomMerchantScreen extends AbstractContainerScreen<MerchantMenu> {

    private static final int PANEL_WIDTH = 276;
    private static final int PANEL_HEIGHT = 166;
    private static final int PANEL_PADDING = 4;
    private static final int TRADE_SLOT_COUNT = 3;

    private static final int TRADE_LIST_X = 5;
    private static final int TRADE_LIST_Y = 18;
    private static final int TRADE_BTN_W = 88;
    private static final int TRADE_BTN_H = 20;
    private static final int VISIBLE_TRADES = 7;

    private static final int SCROLLBAR_X = 95;
    private static final int SCROLLBAR_Y = 18;
    private static final int SCROLLBAR_W = 5;
    private static final int SCROLLBAR_H = VISIBLE_TRADES * TRADE_BTN_H;
    private static final int SCROLL_THUMB_H = 27;

    private static final int XP_BAR_X = 136;
    private static final int XP_BAR_Y = 16;
    private static final int XP_BAR_W = 102;
    private static final int XP_BAR_H = 5;

    private static final int ARROW_X = 189;
    private static final int ARROW_Y = 40;

    private static final int TITLE_COLOR = 0xFFEAEAEF;
    private static final int SUBTITLE_COLOR = 0xFFCCCCCC;
    private static final int INV_LABEL_COLOR = 0xFF999999;
    private static final int ARROW_COLOR = 0xFFCCCCCC;
    private static final int OUT_OF_STOCK_COLOR = 0xFFFF5555;

    private static final Component TRADES_LABEL = Component.translatable("merchant.trades");
    private static final Component LEVEL_SEPARATOR = Component.literal(" - ");

    private static final SDFRectTexture TRADE_LIST_CARD = SDFRectTexture.of(0x12FFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(6).setStroke(0.6f);
    private static final SDFRectTexture TRADE_BTN = SDFRectTexture.of(0x16FFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(4).setStroke(0.55f);
    private static final SDFRectTexture TRADE_BTN_HOVER = SDFRectTexture.of(0x2CFFFFFF)
            .setBorderColor(0x66FFFFFF).setRadius(4).setStroke(0.75f);
    private static final SDFRectTexture TRADE_BTN_SELECTED = SDFRectTexture.of(0x3656C2FF)
            .setBorderColor(0xAA56D1FF).setRadius(4).setStroke(0.9f);
    private static final SDFRectTexture TRADE_BTN_DISABLED = SDFRectTexture.of(0x10000000)
            .setBorderColor(0x24FF5555).setRadius(4).setStroke(0.55f);
    private static final SDFRectTexture SCROLL_TRACK = SDFRectTexture.of(0x18FFFFFF).setRadius(2.5f);
    private static final SDFRectTexture SCROLL_THUMB = SDFRectTexture.of(0x66FFFFFF).setRadius(2.5f);
    private static final SDFRectTexture XP_TRACK = SDFRectTexture.of(0x22FFFFFF).setRadius(2.5f);
    private static final SDFRectTexture XP_FILL = SDFRectTexture.of(0xFF34D399).setRadius(2.5f);

    private int shopItem = -1;
    private int scrollOff;
    private boolean isDragging;

    public CustomMerchantScreen(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = PANEL_WIDTH;
        this.imageHeight = PANEL_HEIGHT;
        this.inventoryLabelX = 107;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    private void selectTrade(int index) {
        this.shopItem = index;
        this.menu.setSelectionHint(index);
        this.menu.tryMoveItems(index);
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundSelectTradePacket(index));
        }
    }

    private boolean canScroll(int offerCount) {
        return offerCount > VISIBLE_TRADES;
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

        // Glass container behind trade offers
        TRADE_LIST_CARD.draw(
                graphics, mouseX, mouseY,
                leftPos + TRADE_LIST_X - 1, topPos + TRADE_LIST_Y - 1,
                TRADE_BTN_W + SCROLLBAR_W + 6, SCROLLBAR_H + 2,
                partialTick
        );

        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < TRADE_SLOT_COUNT, partialTick
            );
        }

        // Trade arrow between input slots and result slot
        graphics.drawString(font, "→", leftPos + ARROW_X, topPos + ARROW_Y, ARROW_COLOR, false);

        // Villager XP progress bar
        if (menu.showProgressBar()) {
            int level = menu.getTraderLevel();
            int xp = menu.getTraderXp();
            if (level < 5) {
                int minXp = VillagerData.getMinXpPerLevel(level);
                int maxXp = VillagerData.getMaxXpPerLevel(level);
                float frac = maxXp > minXp ? Math.clamp((xp - minXp) / (float) (maxXp - minXp), 0.0f, 1.0f) : 1.0f;
                XP_TRACK.draw(graphics, mouseX, mouseY, leftPos + XP_BAR_X, topPos + XP_BAR_Y, XP_BAR_W, XP_BAR_H, partialTick);
                if (frac > 0.0f) {
                    XP_FILL.draw(graphics, mouseX, mouseY, leftPos + XP_BAR_X, topPos + XP_BAR_Y, Math.max(4.0f, XP_BAR_W * frac), XP_BAR_H, partialTick);
                }
            }
        }

        // Glass trade offer buttons & scrollbar
        MerchantOffers offers = menu.getOffers();
        int sbX = leftPos + SCROLLBAR_X;
        int sbY = topPos + SCROLLBAR_Y;
        SCROLL_TRACK.draw(graphics, mouseX, mouseY, sbX, sbY, SCROLLBAR_W, SCROLLBAR_H, partialTick);
        if (canScroll(offers.size())) {
            int maxScroll = offers.size() - VISIBLE_TRADES;
            float frac = maxScroll > 0 ? (float) scrollOff / maxScroll : 0.0f;
            int thumbY = sbY + Math.round((SCROLLBAR_H - SCROLL_THUMB_H) * frac);
            SCROLL_THUMB.draw(graphics, mouseX, mouseY, sbX, thumbY, SCROLLBAR_W, SCROLL_THUMB_H, partialTick);
        }

        int listX = leftPos + TRADE_LIST_X;
        int listY = topPos + TRADE_LIST_Y;
        int visibleCount = Math.min(VISIBLE_TRADES, offers.size() - scrollOff);
        for (int row = 0; row < visibleCount; row++) {
            int offerIdx = row + scrollOff;
            MerchantOffer offer = offers.get(offerIdx);
            int bx = listX;
            int by = listY + row * TRADE_BTN_H;
            boolean hovered = mouseX >= bx && mouseX < bx + TRADE_BTN_W && mouseY >= by && mouseY < by + TRADE_BTN_H;
            boolean selected = offerIdx == shopItem;

            SDFRectTexture btnTex = offer.isOutOfStock()
                    ? TRADE_BTN_DISABLED
                    : (selected ? TRADE_BTN_SELECTED : (hovered ? TRADE_BTN_HOVER : TRADE_BTN));
            btnTex.draw(graphics, mouseX, mouseY, bx + 0.5f, by + 0.5f, TRADE_BTN_W - 1.0f, TRADE_BTN_H - 1.0f, partialTick);

            ItemStack costA = offer.getCostA();
            ItemStack costB = offer.getCostB();
            ItemStack result = offer.getResult();

            graphics.renderFakeItem(costA, bx + 4, by + 2);
            graphics.renderItemDecorations(font, costA, bx + 4, by + 2);

            if (!costB.isEmpty()) {
                graphics.renderFakeItem(costB, bx + 26, by + 2);
                graphics.renderItemDecorations(font, costB, bx + 26, by + 2);
            }

            String symbol = offer.isOutOfStock() ? "×" : "→";
            int symColor = offer.isOutOfStock() ? OUT_OF_STOCK_COLOR : ARROW_COLOR;
            graphics.drawString(font, symbol, bx + 52, by + 6, symColor, false);

            graphics.renderFakeItem(result, bx + 68, by + 2);
            graphics.renderItemDecorations(font, result, bx + 68, by + 2);
        }
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        MerchantOffers offers = menu.getOffers();
        int listX = leftPos + TRADE_LIST_X;
        int listY = topPos + TRADE_LIST_Y;
        int visibleCount = Math.min(VISIBLE_TRADES, offers.size() - scrollOff);
        for (int row = 0; row < visibleCount; row++) {
            int offerIdx = row + scrollOff;
            MerchantOffer offer = offers.get(offerIdx);
            int by = listY + row * TRADE_BTN_H;
            if (mouseY >= by && mouseY < by + TRADE_BTN_H) {
                if (mouseX >= listX + 4 && mouseX < listX + 20) {
                    graphics.renderTooltip(font, offer.getCostA(), mouseX, mouseY);
                } else if (!offer.getCostB().isEmpty() && mouseX >= listX + 26 && mouseX < listX + 42) {
                    graphics.renderTooltip(font, offer.getCostB(), mouseX, mouseY);
                } else if (mouseX >= listX + 68 && mouseX < listX + 84) {
                    graphics.renderTooltip(font, offer.getResult(), mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.isDragging = false;
        MerchantOffers offers = menu.getOffers();
        int listX = leftPos + TRADE_LIST_X;
        int listY = topPos + TRADE_LIST_Y;
        int visibleCount = Math.min(VISIBLE_TRADES, offers.size() - scrollOff);
        for (int row = 0; row < visibleCount; row++) {
            int by = listY + row * TRADE_BTN_H;
            if (mouseX >= listX && mouseX < listX + TRADE_BTN_W && mouseY >= by && mouseY < by + TRADE_BTN_H) {
                selectTrade(row + scrollOff);
                return true;
            }
        }

        int sbX = leftPos + SCROLLBAR_X - 2;
        int sbY = topPos + SCROLLBAR_Y;
        if (canScroll(offers.size()) && mouseX >= sbX && mouseX < sbX + SCROLLBAR_W + 4 && mouseY >= sbY && mouseY < sbY + SCROLLBAR_H) {
            this.isDragging = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        int offerCount = menu.getOffers().size();
        if (this.isDragging && canScroll(offerCount)) {
            int sbTop = topPos + SCROLLBAR_Y;
            int maxScroll = offerCount - VISIBLE_TRADES;
            float frac = Mth.clamp(((float) mouseY - sbTop - SCROLL_THUMB_H * 0.5f) / (SCROLLBAR_H - SCROLL_THUMB_H), 0.0f, 1.0f);
            this.scrollOff = Math.round(frac * maxScroll);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int offerCount = menu.getOffers().size();
        if (canScroll(offerCount)) {
            int maxScroll = offerCount - VISIBLE_TRADES;
            this.scrollOff = Mth.clamp((int) (this.scrollOff - scrollY), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, mouseX, mouseY, slot.x - 1, slot.y - 1, CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int level = menu.getTraderLevel();
        if (level > 0 && level <= 5 && menu.showProgressBar()) {
            Component header = title.copy().append(LEVEL_SEPARATOR).append(Component.translatable("merchant.level." + level));
            int w = font.width(header);
            graphics.drawString(font, header, 49 + imageWidth / 2 - w / 2, 6, TITLE_COLOR, false);
        } else {
            graphics.drawString(font, title, 49 + imageWidth / 2 - font.width(title) / 2, 6, TITLE_COLOR, false);
        }
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, INV_LABEL_COLOR, false);
        int tradesW = font.width(TRADES_LABEL);
        graphics.drawString(font, TRADES_LABEL, 5 - tradesW / 2 + 48, 6, SUBTITLE_COLOR, false);
    }
}
