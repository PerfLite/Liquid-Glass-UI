package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class CustomStonecutterScreen extends AbstractContainerScreen<StonecutterMenu> {

    private static final int PANEL_PADDING = 4;
    private static final int CONTAINER_SLOT_COUNT = 2;

    private static final int RECIPES_X = 52;
    private static final int RECIPES_Y = 14;
    private static final int RECIPES_COLS = 4;
    private static final int RECIPES_ROWS = 3;
    private static final int RECIPE_BTN_W = 16;
    private static final int RECIPE_BTN_H = 18;
    private static final int VISIBLE_RECIPES = RECIPES_COLS * RECIPES_ROWS;

    private static final int SCROLLBAR_X = 119;
    private static final int SCROLLBAR_Y = 15;
    private static final int SCROLLBAR_W = 6;
    private static final int SCROLLBAR_H = 54;
    private static final int SCROLL_THUMB_H = 15;

    private static final int TITLE_COLOR = 0xFFCCCCCC;
    private static final int INV_LABEL_COLOR = 0xFF999999;

    private static final SDFRectTexture GRID_TRAY = SDFRectTexture.of(0x14FFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(5).setStroke(0.6f);
    private static final SDFRectTexture RECIPE_BTN = SDFRectTexture.of(0x16FFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(3).setStroke(0.5f);
    private static final SDFRectTexture RECIPE_BTN_HOVER = SDFRectTexture.of(0x30FFFFFF)
            .setBorderColor(0x70FFFFFF).setRadius(3).setStroke(0.75f);
    private static final SDFRectTexture RECIPE_BTN_SELECTED = SDFRectTexture.of(0x3856C2FF)
            .setBorderColor(0xAA56D1FF).setRadius(3).setStroke(0.9f);
    private static final SDFRectTexture SCROLL_TRACK = SDFRectTexture.of(0x18FFFFFF).setRadius(3);
    private static final SDFRectTexture SCROLL_THUMB = SDFRectTexture.of(0x66FFFFFF).setRadius(3);

    private float scrollOffs;
    private boolean scrolling;
    private int startIndex;
    private boolean displayRecipes;

    public CustomStonecutterScreen(StonecutterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        menu.registerUpdateListener(this::containerChanged);
        this.titleLabelY--;
    }

    private void containerChanged() {
        this.displayRecipes = this.menu.hasInputItem();
        if (!this.displayRecipes) {
            this.scrollOffs = 0.0f;
            this.startIndex = 0;
        }
    }

    private int getOffscreenRows() {
        return (this.menu.getNumRecipes() + RECIPES_COLS - 1) / RECIPES_COLS - RECIPES_ROWS;
    }

    private boolean isScrollBarActive() {
        return this.displayRecipes && this.menu.getNumRecipes() > VISIBLE_RECIPES;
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
                    slot.hasItem(), i < CONTAINER_SLOT_COUNT, partialTick
            );
        }

        // Recipe grid glass tray
        int gridX = leftPos + RECIPES_X;
        int gridY = topPos + RECIPES_Y;
        GRID_TRAY.draw(
                graphics, mouseX, mouseY,
                gridX - 1, gridY - 1,
                RECIPES_COLS * RECIPE_BTN_W + 2, RECIPES_ROWS * RECIPE_BTN_H + 2,
                partialTick
        );

        // Scrollbar
        int sbX = leftPos + SCROLLBAR_X + 3;
        int sbY = topPos + SCROLLBAR_Y;
        SCROLL_TRACK.draw(graphics, mouseX, mouseY, sbX, sbY, SCROLLBAR_W, SCROLLBAR_H, partialTick);
        if (isScrollBarActive()) {
            int thumbY = sbY + Math.round((SCROLLBAR_H - SCROLL_THUMB_H) * scrollOffs);
            SCROLL_THUMB.draw(graphics, mouseX, mouseY, sbX, thumbY, SCROLLBAR_W, SCROLL_THUMB_H, partialTick);
        }

        // Visible recipe buttons & item icons
        if (displayRecipes && minecraft != null && minecraft.level != null) {
            List<RecipeHolder<StonecutterRecipe>> recipes = menu.getRecipes();
            int maxIdx = Math.min(startIndex + VISIBLE_RECIPES, recipes.size());
            for (int i = startIndex; i < maxIdx; i++) {
                int local = i - startIndex;
                int bx = gridX + (local % RECIPES_COLS) * RECIPE_BTN_W;
                int by = gridY + (local / RECIPES_COLS) * RECIPE_BTN_H;
                boolean selected = i == menu.getSelectedRecipeIndex();
                boolean hovered = mouseX >= bx && mouseX < bx + RECIPE_BTN_W && mouseY >= by && mouseY < by + RECIPE_BTN_H;

                SDFRectTexture btnTex = selected ? RECIPE_BTN_SELECTED : (hovered ? RECIPE_BTN_HOVER : RECIPE_BTN);
                btnTex.draw(graphics, mouseX, mouseY, bx + 0.5f, by + 0.5f, RECIPE_BTN_W - 1.0f, RECIPE_BTN_H - 1.0f, partialTick);

                graphics.renderItem(recipes.get(i).value().getResultItem(minecraft.level.registryAccess()), bx, by + 1);
            }
        }
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (displayRecipes && minecraft != null && minecraft.level != null) {
            int gridX = leftPos + RECIPES_X;
            int gridY = topPos + RECIPES_Y;
            List<RecipeHolder<StonecutterRecipe>> recipes = menu.getRecipes();
            int maxIdx = Math.min(startIndex + VISIBLE_RECIPES, recipes.size());
            for (int i = startIndex; i < maxIdx; i++) {
                int local = i - startIndex;
                int bx = gridX + (local % RECIPES_COLS) * RECIPE_BTN_W;
                int by = gridY + (local / RECIPES_COLS) * RECIPE_BTN_H;
                if (mouseX >= bx && mouseX < bx + RECIPE_BTN_W && mouseY >= by && mouseY < by + RECIPE_BTN_H) {
                    graphics.renderTooltip(font, recipes.get(i).value().getResultItem(minecraft.level.registryAccess()), mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.scrolling = false;
        if (this.displayRecipes && minecraft != null && minecraft.player != null && minecraft.gameMode != null) {
            int gridX = leftPos + RECIPES_X;
            int gridY = topPos + RECIPES_Y;
            int maxIdx = Math.min(startIndex + VISIBLE_RECIPES, menu.getNumRecipes());
            for (int i = startIndex; i < maxIdx; i++) {
                int local = i - startIndex;
                int bx = gridX + (local % RECIPES_COLS) * RECIPE_BTN_W;
                int by = gridY + (local / RECIPES_COLS) * RECIPE_BTN_H;
                if (mouseX >= bx && mouseX < bx + RECIPE_BTN_W && mouseY >= by && mouseY < by + RECIPE_BTN_H) {
                    if (menu.clickMenuButton(minecraft.player, i)) {
                        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0f));
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
                        return true;
                    }
                }
            }

            int sbX = leftPos + SCROLLBAR_X;
            int sbY = topPos + SCROLLBAR_Y;
            if (mouseX >= sbX && mouseX < sbX + 12 && mouseY >= sbY && mouseY < sbY + SCROLLBAR_H) {
                this.scrolling = true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling && isScrollBarActive()) {
            int sbTop = topPos + SCROLLBAR_Y;
            int sbBot = sbTop + SCROLLBAR_H;
            this.scrollOffs = Mth.clamp(((float) mouseY - sbTop - SCROLL_THUMB_H * 0.5f) / (sbBot - sbTop - SCROLL_THUMB_H), 0.0f, 1.0f);
            this.startIndex = (int) (this.scrollOffs * getOffscreenRows() + 0.5) * RECIPES_COLS;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isScrollBarActive()) {
            int offscreen = getOffscreenRows();
            this.scrollOffs = Mth.clamp(this.scrollOffs - (float) scrollY / offscreen, 0.0f, 1.0f);
            this.startIndex = (int) (this.scrollOffs * offscreen + 0.5) * RECIPES_COLS;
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
