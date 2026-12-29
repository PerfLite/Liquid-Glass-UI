package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import com.CustomUI.ui.GlassTextures;
import com.CustomUI.ui.LiquidGlassRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.gui.CreativeTabsScreenPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CustomCreativeScreenMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Unique
    private static final int CUSTOMUI$PANEL_PADDING = 4;
    @Unique
    private static final float CUSTOMUI$PANEL_RADIUS = 5.0f;
    @Unique
    private static final float CUSTOMUI$TAB_WIDTH = 24.0f;
    @Unique
    private static final float CUSTOMUI$TAB_HEIGHT = 24.0f;
    @Unique
    private static final float CUSTOMUI$TAB_RADIUS = 7.0f;
    @Unique
    private static final float CUSTOMUI$TAB_X_OFFSET = 1.0f;
    @Unique
    private static final int CUSTOMUI$TAB_TOP_Y_OFFSET = 27;
    @Unique
    private static final int CUSTOMUI$TAB_BOTTOM_Y_OFFSET = 3;
    @Unique
    private static final int CUSTOMUI$TAB_ICON_OFFSET_X = 4;
    @Unique
    private static final int CUSTOMUI$TAB_ICON_OFFSET_Y = 4;
    @Unique
    private static final float CUSTOMUI$TAB_CLIP_OVERDRAW = 8.0f;
    @Unique
    private static final int CUSTOMUI$TAB_SCISSOR_PAD = 2;
    @Unique
    private static final float CUSTOMUI$TAB_SEAM_HEIGHT = 2.6f;
    @Unique
    private static final float CUSTOMUI$TAB_SEAM_INSET = 1.2f;
    @Unique
    private static final float CUSTOMUI$TAB_BORDER_IDLE_ALPHA = 0.24f;
    @Unique
    private static final float CUSTOMUI$TAB_BORDER_IDLE_WIDTH = 0.9f;
    @Unique
    private static final double CUSTOMUI$BOB_SPEED = 3.5;
    @Unique
    private static final float CUSTOMUI$BOB_AMPLITUDE = 1.3f;

    @Unique
    private static final int CUSTOMUI$SCROLLBAR_OFFSET_X = 175;
    @Unique
    private static final int CUSTOMUI$SCROLLBAR_OFFSET_Y = 18;
    @Unique
    private static final float CUSTOMUI$SCROLLBAR_WIDTH = 6.0f;
    @Unique
    private static final int CUSTOMUI$SCROLLBAR_CENTER_SHIFT = 3;
    @Unique
    private static final float CUSTOMUI$SCROLLBAR_HEIGHT = 112.0f;
    @Unique
    private static final float CUSTOMUI$SCROLL_THUMB_HEIGHT = 15.0f;

    @Unique
    private static final int CUSTOMUI$SEARCH_PAD_X = 4;
    @Unique
    private static final int CUSTOMUI$SEARCH_PAD_Y = 3;
    @Unique
    private static final int CUSTOMUI$SEARCH_HEIGHT = 14;

    @Unique
    private static final int CUSTOMUI$PREVIEW_X1 = 73;
    @Unique
    private static final int CUSTOMUI$PREVIEW_Y1 = 6;
    @Unique
    private static final int CUSTOMUI$PREVIEW_X2 = 105;
    @Unique
    private static final int CUSTOMUI$PREVIEW_Y2 = 49;
    @Unique
    private static final int CUSTOMUI$PREVIEW_SCALE = 20;
    @Unique
    private static final float CUSTOMUI$PREVIEW_Y_OFFSET = 0.0625f;

    @Unique
    private static final int CUSTOMUI$TITLE_COLOR = 0xFFEAEAEF;
    @Unique
    private static final int CUSTOMUI$TRASH_CROSS_COLOR = 0xCCFF6666;
    @Unique
    private static final int CUSTOMUI$TAB_LABEL_X = 8;
    @Unique
    private static final int CUSTOMUI$TAB_LABEL_Y = 6;

    @Unique
    private boolean customui$blurReady = false;

    @Shadow
    private static CreativeModeTab selectedTab;
    @Shadow
    private CreativeTabsScreenPage currentPage;
    @Shadow
    private EditBox searchBox;
    @Shadow
    private float scrollOffs;
    @Shadow
    @Nullable
    private Slot destroyItemSlot;

    @Shadow
    private int getTabX(CreativeModeTab tab) {
        throw new AssertionError();
    }

    @Shadow
    protected abstract void renderTabButton(GuiGraphics graphics, CreativeModeTab tab);

    @Shadow
    private boolean canScroll() {
        throw new AssertionError();
    }

    protected CustomCreativeScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, CustomUITheme.DIM_BG);
        this.renderBg(graphics, partialTick, mouseX, mouseY);
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void customui$renderGlassBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        // Capture and blur the world backdrop once for panel, tabs, buttons, and effect cards
        this.customui$blurReady = LiquidGlassRenderer.captureAndBlur(
                graphics, partialTick, LiquidGlassRenderer.DEFAULT_BLUR_RADIUS
        );

        // Draw unselected tabs behind the main frosted panel
        for (CreativeModeTab tab : this.currentPage.getVisibleTabs()) {
            if (tab != selectedTab) {
                this.renderTabButton(graphics, tab);
            }
        }

        // Main frosted glass container panel (reuses the captured blur)
        float px = this.leftPos - CUSTOMUI$PANEL_PADDING;
        float py = this.topPos - CUSTOMUI$PANEL_PADDING;
        float pw = this.imageWidth + CUSTOMUI$PANEL_PADDING * 2;
        float ph = this.imageHeight + CUSTOMUI$PANEL_PADDING * 2;
        if (this.customui$blurReady) {
            LiquidGlassRenderer.drawCaptured(
                    graphics, px, py, pw, ph,
                    CUSTOMUI$PANEL_RADIUS, LiquidGlassRenderer.DEFAULT_BORDER_WIDTH,
                    LiquidGlassRenderer.DEFAULT_TINT_R,
                    LiquidGlassRenderer.DEFAULT_TINT_G,
                    LiquidGlassRenderer.DEFAULT_TINT_B,
                    LiquidGlassRenderer.DEFAULT_TINT_A,
                    LiquidGlassRenderer.DEFAULT_BORDER_R,
                    LiquidGlassRenderer.DEFAULT_BORDER_G,
                    LiquidGlassRenderer.DEFAULT_BORDER_B,
                    LiquidGlassRenderer.DEFAULT_BORDER_A
            );
        } else {
            CustomUITheme.PANEL.draw(graphics, mouseX, mouseY, px, py, pw, ph, partialTick);
        }

        // Draw visible slots with the user's active slot style (Etched / Adaptive)
        boolean isInventoryTab = selectedTab.getType() == CreativeModeTab.Type.INVENTORY;
        for (Slot slot : this.menu.slots) {
            if (slot.x < 0 || slot.y < 0) {
                continue;
            }
            int sx = this.leftPos + slot.x - 1;
            int sy = this.topPos + slot.y - 1;
            if (isInventoryTab && slot == this.destroyItemSlot) {
                GlassTextures.CREATIVE_TRASH_SLOT.draw(
                        graphics, mouseX, mouseY,
                        sx + 0.5f, sy + 0.5f,
                        CustomUITheme.SLOT_SIZE - 1.0f, CustomUITheme.SLOT_SIZE - 1.0f,
                        partialTick
                );
                String cross = "×";
                graphics.drawString(
                        this.font, cross,
                        sx + (CustomUITheme.SLOT_SIZE - this.font.width(cross)) / 2,
                        sy + 5,
                        CUSTOMUI$TRASH_CROSS_COLOR, false
                );
            } else {
                boolean isContainerSlot = slot.y < 100;
                CustomUITheme.drawSlot(
                        graphics, mouseX, mouseY,
                        sx, sy,
                        CustomUITheme.SLOT_SIZE, CustomUITheme.SLOT_SIZE,
                        slot.hasItem(), isContainerSlot, partialTick
                );
            }
        }

        // Rounded glass background behind the search box
        if (this.searchBox != null && this.searchBox.isVisible()) {
            GlassTextures.SEARCH_BG.draw(
                    graphics, mouseX, mouseY,
                    this.searchBox.getX() - CUSTOMUI$SEARCH_PAD_X,
                    this.searchBox.getY() - CUSTOMUI$SEARCH_PAD_Y,
                    this.searchBox.getWidth() + CUSTOMUI$SEARCH_PAD_X * 2,
                    CUSTOMUI$SEARCH_HEIGHT,
                    partialTick
            );
            this.searchBox.render(graphics, mouseX, mouseY, partialTick);
        }

        // Slim rounded scrollbar
        if (selectedTab.canScroll()) {
            float sbX = this.leftPos + CUSTOMUI$SCROLLBAR_OFFSET_X + CUSTOMUI$SCROLLBAR_CENTER_SHIFT;
            float sbY = this.topPos + CUSTOMUI$SCROLLBAR_OFFSET_Y;
            GlassTextures.CREATIVE_SCROLL_TRACK.draw(
                    graphics, mouseX, mouseY,
                    sbX, sbY, CUSTOMUI$SCROLLBAR_WIDTH, CUSTOMUI$SCROLLBAR_HEIGHT,
                    partialTick
            );
            if (this.canScroll()) {
                float thumbY = sbY + (CUSTOMUI$SCROLLBAR_HEIGHT - CUSTOMUI$SCROLL_THUMB_HEIGHT) * this.scrollOffs;
                GlassTextures.CREATIVE_SCROLL_THUMB.draw(
                        graphics, mouseX, mouseY,
                        sbX, thumbY, CUSTOMUI$SCROLLBAR_WIDTH, CUSTOMUI$SCROLL_THUMB_HEIGHT,
                        partialTick
                );
            }
        }

        // Draw active tab on top and seamlessly erase the panel border segment underneath
        if (this.currentPage.getVisibleTabs().contains(selectedTab)) {
            this.renderTabButton(graphics, selectedTab);
        }

        // 3D player preview card on the survival inventory tab
        if (isInventoryTab && this.minecraft != null && this.minecraft.player != null) {
            int px1 = this.leftPos + CUSTOMUI$PREVIEW_X1;
            int py1 = this.topPos + CUSTOMUI$PREVIEW_Y1;
            int px2 = this.leftPos + CUSTOMUI$PREVIEW_X2;
            int py2 = this.topPos + CUSTOMUI$PREVIEW_Y2;
            GlassTextures.CREATIVE_PREVIEW_BOX.draw(graphics, mouseX, mouseY, px1, py1, px2 - px1, py2 - py1, partialTick);
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    graphics,
                    px1, py1, px2, py2,
                    CUSTOMUI$PREVIEW_SCALE,
                    CUSTOMUI$PREVIEW_Y_OFFSET,
                    mouseX, mouseY,
                    this.minecraft.player
            );
        }

        ci.cancel();
    }

    @Inject(method = "renderTabButton", at = @At("HEAD"), cancellable = true)
    private void customui$renderGlassTab(GuiGraphics graphics, CreativeModeTab tab, CallbackInfo ci) {
        boolean isSelected = tab == selectedTab;
        boolean isTop = this.currentPage.isTop(tab);
        float x = this.leftPos + this.getTabX(tab) + CUSTOMUI$TAB_X_OFFSET;
        float y = isTop
                ? this.topPos - CUSTOMUI$TAB_TOP_Y_OFFSET
                : this.topPos + this.imageHeight + CUSTOMUI$TAB_BOTTOM_Y_OFFSET;

        float panelEdgeY = isTop
                ? (this.topPos - CUSTOMUI$PANEL_PADDING)
                : (this.topPos + this.imageHeight + CUSTOMUI$PANEL_PADDING);
        float drawY = isTop ? y : (panelEdgeY - CUSTOMUI$TAB_CLIP_OVERDRAW);
        float drawH = CUSTOMUI$TAB_HEIGHT + CUSTOMUI$TAB_CLIP_OVERDRAW;

        int clipLeft = Math.round(x) - CUSTOMUI$TAB_SCISSOR_PAD;
        int clipRight = Math.round(x + CUSTOMUI$TAB_WIDTH) + CUSTOMUI$TAB_SCISSOR_PAD;
        int activeOverlap = isSelected ? 1 : 0;
        int clipTop = isTop
                ? Math.round(y) - CUSTOMUI$TAB_SCISSOR_PAD
                : Math.round(panelEdgeY) - activeOverlap;
        int clipBottom = isTop
                ? Math.round(panelEdgeY) + activeOverlap
                : Math.round(y + CUSTOMUI$TAB_HEIGHT) + CUSTOMUI$TAB_SCISSOR_PAD;

        float borderW = isSelected ? LiquidGlassRenderer.DEFAULT_BORDER_WIDTH : CUSTOMUI$TAB_BORDER_IDLE_WIDTH;
        float borderA = isSelected ? LiquidGlassRenderer.DEFAULT_BORDER_A : CUSTOMUI$TAB_BORDER_IDLE_ALPHA;

        graphics.enableScissor(clipLeft, clipTop, clipRight, clipBottom);
        LiquidGlassRenderer.drawCaptured(
                graphics, x, drawY, CUSTOMUI$TAB_WIDTH, drawH,
                CUSTOMUI$TAB_RADIUS, borderW,
                LiquidGlassRenderer.DEFAULT_TINT_R,
                LiquidGlassRenderer.DEFAULT_TINT_G,
                LiquidGlassRenderer.DEFAULT_TINT_B,
                LiquidGlassRenderer.DEFAULT_TINT_A,
                LiquidGlassRenderer.DEFAULT_BORDER_R,
                LiquidGlassRenderer.DEFAULT_BORDER_G,
                LiquidGlassRenderer.DEFAULT_BORDER_B,
                borderA
        );
        graphics.disableScissor();

        // Erase the panel border segment under the active tab using the exact same blurred frosted glass
        if (isSelected) {
            float seamY = isTop ? (panelEdgeY - 0.6f) : (panelEdgeY - CUSTOMUI$TAB_SEAM_HEIGHT + 0.6f);
            LiquidGlassRenderer.drawCaptured(
                    graphics,
                    x + CUSTOMUI$TAB_SEAM_INSET, seamY,
                    CUSTOMUI$TAB_WIDTH - CUSTOMUI$TAB_SEAM_INSET * 2.0f, CUSTOMUI$TAB_SEAM_HEIGHT,
                    0.0f, 0.0f,
                    LiquidGlassRenderer.DEFAULT_TINT_R,
                    LiquidGlassRenderer.DEFAULT_TINT_G,
                    LiquidGlassRenderer.DEFAULT_TINT_B,
                    LiquidGlassRenderer.DEFAULT_TINT_A,
                    0.0f, 0.0f, 0.0f, 0.0f
            );
        }

        float bobY = 0.0f;
        if (isSelected) {
            double timeSec = System.nanoTime() / 1_000_000_000.0;
            bobY = (float) Math.sin(timeSec * CUSTOMUI$BOB_SPEED) * CUSTOMUI$BOB_AMPLITUDE;
        }

        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, bobY, 100.0F);
        int iconX = Math.round(x) + CUSTOMUI$TAB_ICON_OFFSET_X;
        int iconY = Math.round(y) + CUSTOMUI$TAB_ICON_OFFSET_Y;
        ItemStack icon = tab.getIconItem();
        graphics.renderItem(icon, iconX, iconY);
        graphics.renderItemDecorations(this.font, icon, iconX, iconY);
        graphics.pose().popPose();

        ci.cancel();
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
    private void customui$renderLightTabTitle(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (selectedTab.showTitle()) {
            graphics.drawString(
                    this.font,
                    selectedTab.getDisplayName(),
                    CUSTOMUI$TAB_LABEL_X,
                    CUSTOMUI$TAB_LABEL_Y,
                    CUSTOMUI$TITLE_COLOR,
                    false
            );
        }
        ci.cancel();
    }
}
