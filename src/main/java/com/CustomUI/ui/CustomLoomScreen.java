package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class CustomLoomScreen extends AbstractContainerScreen<LoomMenu> {

    private static final int PANEL_PADDING = 4;
    private static final int LOOM_SLOT_COUNT = 4;

    private static final int PATTERNS_X = 60;
    private static final int PATTERNS_Y = 13;
    private static final int PATTERN_COLS = 4;
    private static final int PATTERN_ROWS = 4;
    private static final int PATTERN_BTN_SIZE = 14;

    private static final int SCROLLBAR_X = 121;
    private static final int SCROLLBAR_Y = 13;
    private static final int SCROLLBAR_W = 6;
    private static final int SCROLLBAR_H = 56;
    private static final int SCROLL_THUMB_H = 15;

    private static final int PREVIEW_X = 138;
    private static final int PREVIEW_Y = 7;
    private static final int PREVIEW_W = 26;
    private static final int PREVIEW_H = 44;

    private static final int TITLE_COLOR = 0xFFCCCCCC;
    private static final int INV_LABEL_COLOR = 0xFF999999;

    private static final SDFRectTexture TRAY_TEX = SDFRectTexture.of(0x14FFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(5).setStroke(0.6f);
    private static final SDFRectTexture PATTERN_BTN = SDFRectTexture.of(0x16FFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(3).setStroke(0.5f);
    private static final SDFRectTexture PATTERN_BTN_HOVER = SDFRectTexture.of(0x30FFFFFF)
            .setBorderColor(0x70FFFFFF).setRadius(3).setStroke(0.75f);
    private static final SDFRectTexture PATTERN_BTN_SELECTED = SDFRectTexture.of(0x3856C2FF)
            .setBorderColor(0xAA56D1FF).setRadius(3).setStroke(0.9f);
    private static final SDFRectTexture SCROLL_TRACK = SDFRectTexture.of(0x18FFFFFF).setRadius(3);
    private static final SDFRectTexture SCROLL_THUMB = SDFRectTexture.of(0x66FFFFFF).setRadius(3);

    private ModelPart flag;
    private BannerPatternLayers resultBannerPatterns;
    private ItemStack bannerStack = ItemStack.EMPTY;
    private ItemStack dyeStack = ItemStack.EMPTY;
    private ItemStack patternStack = ItemStack.EMPTY;
    private boolean displayPatterns;
    private float scrollOffs;
    private boolean scrolling;
    private int startRow;

    public CustomLoomScreen(LoomMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        menu.registerUpdateListener(this::containerChanged);
        this.titleLabelY -= 2;
    }

    @Override
    protected void init() {
        super.init();
        if (minecraft != null) {
            this.flag = minecraft.getEntityModels().bakeLayer(ModelLayers.BANNER).getChild("flag");
        }
    }

    private void containerChanged() {
        ItemStack result = menu.getResultSlot().getItem();
        if (result.isEmpty()) {
            this.resultBannerPatterns = null;
        } else {
            this.resultBannerPatterns = result.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        }

        ItemStack banner = menu.getBannerSlot().getItem();
        ItemStack dye = menu.getDyeSlot().getItem();
        ItemStack pattern = menu.getPatternSlot().getItem();
        BannerPatternLayers existing = banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        boolean maxPatterns = existing.layers().size() >= 6;
        if (maxPatterns) {
            this.resultBannerPatterns = null;
        }

        if (!ItemStack.matches(banner, this.bannerStack)
                || !ItemStack.matches(dye, this.dyeStack)
                || !ItemStack.matches(pattern, this.patternStack)) {
            this.displayPatterns = !banner.isEmpty() && !dye.isEmpty() && !maxPatterns && !menu.getSelectablePatterns().isEmpty();
        }

        if (this.startRow >= totalRowCount()) {
            this.startRow = 0;
            this.scrollOffs = 0.0f;
        }

        this.bannerStack = banner.copy();
        this.dyeStack = dye.copy();
        this.patternStack = pattern.copy();
    }

    private int totalRowCount() {
        return Mth.positiveCeilDiv(menu.getSelectablePatterns().size(), PATTERN_COLS);
    }

    private boolean isScrollBarActive() {
        return displayPatterns && totalRowCount() > PATTERN_ROWS;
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

        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            CustomUITheme.drawSlot(
                    graphics, mouseX, mouseY,
                    leftPos + slot.x - 1, topPos + slot.y - 1,
                    CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                    slot.hasItem(), i < LOOM_SLOT_COUNT, partialTick
            );
        }

        // Pattern grid glass tray
        int gridX = leftPos + PATTERNS_X;
        int gridY = topPos + PATTERNS_Y;
        TRAY_TEX.draw(
                graphics, mouseX, mouseY,
                gridX - 1, gridY - 1,
                PATTERN_COLS * PATTERN_BTN_SIZE + 2, PATTERN_ROWS * PATTERN_BTN_SIZE + 2,
                partialTick
        );

        // Scrollbar
        int sbX = leftPos + SCROLLBAR_X;
        int sbY = topPos + SCROLLBAR_Y;
        SCROLL_TRACK.draw(graphics, mouseX, mouseY, sbX, sbY, SCROLLBAR_W, SCROLLBAR_H, partialTick);
        if (isScrollBarActive()) {
            int thumbY = sbY + Math.round((SCROLLBAR_H - SCROLL_THUMB_H) * scrollOffs);
            SCROLL_THUMB.draw(graphics, mouseX, mouseY, sbX, thumbY, SCROLLBAR_W, SCROLL_THUMB_H, partialTick);
        }

        // Live 3D banner preview box (flag mesh spans x=[-0.625..0.625], y=[0..2.5] when flag.y = 0)
        TRAY_TEX.draw(graphics, mouseX, mouseY, leftPos + PREVIEW_X, topPos + PREVIEW_Y, PREVIEW_W, PREVIEW_H, partialTick);
        Lighting.setupForFlatItems();
        if (this.resultBannerPatterns != null && this.flag != null && this.bannerStack.getItem() instanceof BannerItem bannerItem) {
            graphics.pose().pushPose();
            graphics.pose().translate(leftPos + PREVIEW_X + PREVIEW_W * 0.5f, topPos + PREVIEW_Y + 4.0f, 0.0f);
            graphics.pose().scale(14.4f, 14.4f, -14.4f);
            this.flag.xRot = 0.0f;
            this.flag.y = 0.0f;
            BannerRenderer.renderPatterns(
                    graphics.pose(), graphics.bufferSource(),
                    15728880, OverlayTexture.NO_OVERLAY,
                    this.flag, ModelBakery.BANNER_BASE, true,
                    bannerItem.getColor(), this.resultBannerPatterns
            );
            graphics.pose().popPose();
            graphics.flush();
        }

        // Selectable pattern thumbnails
        if (this.displayPatterns && this.flag != null) {
            List<Holder<BannerPattern>> patterns = menu.getSelectablePatterns();
            int startIdx = startRow * PATTERN_COLS;
            int maxIdx = Math.min(startIdx + PATTERN_COLS * PATTERN_ROWS, patterns.size());
            for (int i = startIdx; i < maxIdx; i++) {
                int local = i - startIdx;
                int bx = gridX + (local % PATTERN_COLS) * PATTERN_BTN_SIZE;
                int by = gridY + (local / PATTERN_COLS) * PATTERN_BTN_SIZE;
                boolean selected = i == menu.getSelectedBannerPatternIndex();
                boolean hovered = mouseX >= bx && mouseX < bx + PATTERN_BTN_SIZE && mouseY >= by && mouseY < by + PATTERN_BTN_SIZE;

                SDFRectTexture btnTex = selected ? PATTERN_BTN_SELECTED : (hovered ? PATTERN_BTN_HOVER : PATTERN_BTN);
                btnTex.draw(graphics, mouseX, mouseY, bx + 0.5f, by + 0.5f, PATTERN_BTN_SIZE - 1.0f, PATTERN_BTN_SIZE - 1.0f, partialTick);

                renderPatternThumbnail(graphics, patterns.get(i), bx, by);
            }
        }
        Lighting.setupFor3DItems();
    }

    private void renderPatternThumbnail(GuiGraphics graphics, Holder<BannerPattern> pattern, int x, int y) {
        BannerPatternLayers layers = new BannerPatternLayers.Builder().add(pattern, DyeColor.WHITE).build();
        graphics.pose().pushPose();
        graphics.pose().translate(x + PATTERN_BTN_SIZE * 0.5f, y + 2.0f, 0.0f);
        graphics.pose().scale(4.0f, 4.0f, -4.0f);
        this.flag.xRot = 0.0f;
        this.flag.y = 0.0f;
        BannerRenderer.renderPatterns(
                graphics.pose(), graphics.bufferSource(),
                15728880, OverlayTexture.NO_OVERLAY,
                this.flag, ModelBakery.BANNER_BASE, true,
                DyeColor.GRAY, layers
        );
        graphics.pose().popPose();
        graphics.flush();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.scrolling = false;
        if (this.displayPatterns && minecraft != null && minecraft.player != null && minecraft.gameMode != null) {
            int gridX = leftPos + PATTERNS_X;
            int gridY = topPos + PATTERNS_Y;
            int startIdx = startRow * PATTERN_COLS;
            int maxIdx = Math.min(startIdx + PATTERN_COLS * PATTERN_ROWS, menu.getSelectablePatterns().size());
            for (int i = startIdx; i < maxIdx; i++) {
                int local = i - startIdx;
                int bx = gridX + (local % PATTERN_COLS) * PATTERN_BTN_SIZE;
                int by = gridY + (local / PATTERN_COLS) * PATTERN_BTN_SIZE;
                if (mouseX >= bx && mouseX < bx + PATTERN_BTN_SIZE && mouseY >= by && mouseY < by + PATTERN_BTN_SIZE) {
                    if (menu.clickMenuButton(minecraft.player, i)) {
                        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_LOOM_SELECT_PATTERN, 1.0f));
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
                        return true;
                    }
                }
            }

            int sbX = leftPos + SCROLLBAR_X - 2;
            int sbY = topPos + SCROLLBAR_Y;
            if (mouseX >= sbX && mouseX < sbX + 12 && mouseY >= sbY && mouseY < sbY + SCROLLBAR_H) {
                this.scrolling = true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        int offscreen = totalRowCount() - PATTERN_ROWS;
        if (this.scrolling && this.displayPatterns && offscreen > 0) {
            int sbTop = topPos + SCROLLBAR_Y;
            int sbBot = sbTop + SCROLLBAR_H;
            this.scrollOffs = Mth.clamp(((float) mouseY - sbTop - SCROLL_THUMB_H * 0.5f) / (sbBot - sbTop - SCROLL_THUMB_H), 0.0f, 1.0f);
            this.startRow = Math.max((int) (this.scrollOffs * offscreen + 0.5), 0);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int offscreen = totalRowCount() - PATTERN_ROWS;
        if (this.displayPatterns && offscreen > 0) {
            this.scrollOffs = Mth.clamp(this.scrollOffs - (float) scrollY / offscreen, 0.0f, 1.0f);
            this.startRow = Math.max((int) (this.scrollOffs * offscreen + 0.5), 0);
        }
        return true;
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
