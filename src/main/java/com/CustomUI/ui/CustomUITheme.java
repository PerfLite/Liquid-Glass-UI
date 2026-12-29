package com.CustomUI.ui;

import com.CustomUI.CustomUIConfig;
import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.CreateBuffetWorldScreen;
import net.minecraft.client.gui.screens.CreateFlatWorldScreen;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.DirectJoinServerScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.EditServerScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.PresetFlatWorldScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ShareToLanScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.telemetry.TelemetryInfoScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.client.gui.screens.worldselection.ExperimentsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class CustomUITheme {

    public static final int DIM_BG = 0x55000000;
    public static final float PANEL_RADIUS = 10.0f;
    public static final float SLOT_RADIUS = 4.0f;
    public static final float HOTBAR_SLOT_RADIUS = 5.0f;
    public static final int SLOT_SIZE = 18;
    private static final float SLOT_INSET = 0.5f;

    public static final IGuiTexture PANEL = (graphics, mouseX, mouseY, x, y, width, height, partialTicks) ->
            LiquidGlassRenderer.draw(graphics, x, y, width, height, PANEL_RADIUS, partialTicks);

    // Style 1: Etched glass cells (uniform translucent light cells)
    public static final IGuiTexture SLOT_ETCHED_CONTAINER = SDFRectTexture.of(0x22FFFFFF)
            .setBorderColor(0x52FFFFFF).setRadius(SLOT_RADIUS).setStroke(0.9f);

    public static final IGuiTexture SLOT_ETCHED_INV = SDFRectTexture.of(0x1AFFFFFF)
            .setBorderColor(0x40FFFFFF).setRadius(SLOT_RADIUS).setStroke(0.85f);

    // Style 3: Adaptive glass cells (faint when empty, illuminated when occupied)
    public static final IGuiTexture SLOT_ADAPTIVE_EMPTY = SDFRectTexture.of(0x0EFFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(SLOT_RADIUS).setStroke(0.75f);

    public static final IGuiTexture SLOT_ADAPTIVE_FILLED = SLOT_ADAPTIVE_EMPTY;

    // Hotbar slot textures
    private static final IGuiTexture HOTBAR_SLOT_ETCHED = SDFRectTexture.of(0x1CFFFFFF)
            .setBorderColor(0x44FFFFFF).setRadius(HOTBAR_SLOT_RADIUS).setStroke(0.85f);

    private static final IGuiTexture HOTBAR_SLOT_ADAPTIVE_EMPTY = SDFRectTexture.of(0x0EFFFFFF)
            .setBorderColor(0x28FFFFFF).setRadius(HOTBAR_SLOT_RADIUS).setStroke(0.75f);

    private static final IGuiTexture HOTBAR_SLOT_ADAPTIVE_FILLED = HOTBAR_SLOT_ADAPTIVE_EMPTY;

    // Default aliases for compatibility
    public static final IGuiTexture SLOT = SLOT_ETCHED_CONTAINER;
    public static final IGuiTexture SLOT_INV = SLOT_ETCHED_INV;

    public static final IGuiTexture SLOT_HIGHLIGHT = SDFRectTexture.of(0x38FFFFFF)
            .setBorderColor(0x99FFFFFF).setRadius(SLOT_RADIUS).setStroke(0.9f);

    private CustomUITheme() {
    }

    /**
     * Returns {@code true} for vanilla menu/option screens that use frosted-glass buttons,
     * sliders, and scrollbars while preserving vanilla layout and GUI scale behavior.
     */
    public static boolean isGlassMenuScreen(Screen screen) {
        return screen instanceof TitleScreen
                || screen instanceof SelectWorldScreen
                || screen instanceof CreateWorldScreen
                || screen instanceof EditWorldScreen
                || screen instanceof ExperimentsScreen
                || screen instanceof EditGameRulesScreen
                || screen instanceof CreateFlatWorldScreen
                || screen instanceof CreateBuffetWorldScreen
                || screen instanceof PresetFlatWorldScreen
                || screen instanceof BackupConfirmScreen
                || screen instanceof JoinMultiplayerScreen
                || screen instanceof DirectJoinServerScreen
                || screen instanceof EditServerScreen
                || screen instanceof DisconnectedScreen
                || screen instanceof AlertScreen
                || screen instanceof PauseScreen
                || screen instanceof OptionsScreen
                || screen instanceof OptionsSubScreen
                || screen instanceof CustomConfigScreen
                || screen instanceof ShareToLanScreen
                || screen instanceof StatsScreen
                || screen instanceof PackSelectionScreen
                || screen instanceof CreditsAndAttributionScreen
                || screen instanceof TelemetryInfoScreen
                || screen instanceof DeathScreen
                || screen instanceof ConfirmScreen
                || screen instanceof AbstractSignEditScreen
                || screen instanceof BookEditScreen
                || screen instanceof BookViewScreen
                || (screen != null && screen.getClass().getName().endsWith("ModListScreen"))
                || (screen != null && screen.getClass().getName().startsWith("com.mojang.realmsclient."));
    }

    /**
     * Returns {@code true} for any screen whose {@code AbstractButton}/{@code AbstractSliderButton}
     * widgets should render with the frosted-glass style.
     */
    public static boolean isGlassWidgetScreen(Screen screen) {
        return screen instanceof CreativeModeInventoryScreen
                || screen instanceof AdvancementsScreen
                || isGlassMenuScreen(screen);
    }

    /**
     * Draws a container or inventory slot using the active {@link CustomUIConfig.SlotStyle},
     * inset slightly so adjacent rounded cells have clean visual separation.
     */
    public static void drawSlot(
            GuiGraphics graphics, int mouseX, int mouseY,
            float x, float y, float width, float height,
            boolean hasItem, boolean isContainerSlot, float partialTick
    ) {
        IGuiTexture texture = switch (CustomUIConfig.getSlotStyle()) {
            case ADAPTIVE -> hasItem ? SLOT_ADAPTIVE_FILLED : SLOT_ADAPTIVE_EMPTY;
            case ETCHED -> isContainerSlot ? SLOT_ETCHED_CONTAINER : SLOT_ETCHED_INV;
        };
        texture.draw(
                graphics, mouseX, mouseY,
                x + SLOT_INSET, y + SLOT_INSET,
                width - SLOT_INSET * 2.0f, height - SLOT_INSET * 2.0f,
                partialTick
        );
    }

    /**
     * Draws a hotbar slot using the active {@link CustomUIConfig.SlotStyle}.
     */
    public static void drawHotbarSlot(
            GuiGraphics graphics, float x, float y, float size,
            boolean hasItem, float partialTick
    ) {
        IGuiTexture texture = switch (CustomUIConfig.getSlotStyle()) {
            case ADAPTIVE -> hasItem ? HOTBAR_SLOT_ADAPTIVE_FILLED : HOTBAR_SLOT_ADAPTIVE_EMPTY;
            case ETCHED -> HOTBAR_SLOT_ETCHED;
        };
        texture.draw(
                graphics, 0, 0,
                x + SLOT_INSET, y + SLOT_INSET,
                size - SLOT_INSET * 2.0f, size - SLOT_INSET * 2.0f,
                partialTick
        );
    }
}
