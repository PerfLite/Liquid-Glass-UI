package com.CustomUI.ui;

import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Lazy holder for shared {@link SDFRectTexture} instances used by client mixins.
 * Keeping these out of mixin {@code <clinit>} prevents premature LDLib2 registry
 * initialization when mods such as KubeJS load screen classes early during startup.
 */
@OnlyIn(Dist.CLIENT)
public final class GlassTextures {

    // Advancements
    public static final SDFRectTexture ADV_VIEWPORT_TINT = SDFRectTexture.of(0x28000000)
            .setBorderColor(0x32FFFFFF).setRadius(3.0f).setStroke(0.75f);
    public static final SDFRectTexture ADV_TITLE_OBTAINED = SDFRectTexture.of(0xCC5A4210)
            .setBorderColor(0xAAF5C451).setRadius(5.0f).setStroke(0.9f);
    public static final SDFRectTexture ADV_TITLE_UNOBTAINED = SDFRectTexture.of(0xCC1E2630)
            .setBorderColor(0x8856C2FF).setRadius(5.0f).setStroke(0.9f);

    // Beacon buttons
    public static final SDFRectTexture BEACON_BTN_DEFAULT = SDFRectTexture.of(0x18FFFFFF)
            .setBorderColor(0x38FFFFFF).setRadius(5.0f).setStroke(0.7f);
    public static final SDFRectTexture BEACON_BTN_HOVER = SDFRectTexture.of(0x30FFFFFF)
            .setBorderColor(0x78FFFFFF).setRadius(5.0f).setStroke(0.85f);
    public static final SDFRectTexture BEACON_BTN_SELECTED = SDFRectTexture.of(0x4256C2FF)
            .setBorderColor(0xCC56D1FF).setRadius(5.0f).setStroke(1.0f);
    public static final SDFRectTexture BEACON_BTN_DISABLED = SDFRectTexture.of(0x12000000)
            .setBorderColor(0x22FFFFFF).setRadius(5.0f).setStroke(0.6f);

    // Creative screen
    public static final SDFRectTexture SEARCH_BG = SDFRectTexture.of(0x22FFFFFF)
            .setBorderColor(0x48FFFFFF).setRadius(4.0f).setStroke(0.75f);
    public static final SDFRectTexture CREATIVE_SCROLL_TRACK = SDFRectTexture.of(0x1CFFFFFF).setRadius(3.0f);
    public static final SDFRectTexture CREATIVE_SCROLL_THUMB = SDFRectTexture.of(0x70FFFFFF).setRadius(3.0f);
    public static final SDFRectTexture CREATIVE_TRASH_SLOT = SDFRectTexture.of(0x363A1418)
            .setBorderColor(0x66FF6666).setRadius(CustomUITheme.SLOT_RADIUS).setStroke(0.8f);
    public static final SDFRectTexture CREATIVE_PREVIEW_BOX = SDFRectTexture.of(0x14FFFFFF)
            .setBorderColor(0x2EFFFFFF).setRadius(6.0f).setStroke(0.7f);

    // GameMode switcher slots
    public static final SDFRectTexture GAMEMODE_SLOT_BG = SDFRectTexture.of(0x20FFFFFF)
            .setBorderColor(0x44FFFFFF).setRadius(5.0f).setStroke(0.75f);
    public static final SDFRectTexture GAMEMODE_SLOT_SELECTED = SDFRectTexture.of(0x3656C2FF)
            .setBorderColor(0xCC56D1FF).setRadius(5.0f).setStroke(1.2f);

    // Ghost recipe highlights
    public static final SDFRectTexture GHOST_MISSING_SLOT = SDFRectTexture.of(0x406E1C22)
            .setBorderColor(0x99FF5555).setRadius(CustomUITheme.SLOT_RADIUS).setStroke(0.85f);
    public static final SDFRectTexture GHOST_MISSING_RESULT = SDFRectTexture.of(0x406E1C22)
            .setBorderColor(0x99FF5555).setRadius(CustomUITheme.SLOT_RADIUS + 1.0f).setStroke(0.95f);

    // Difficulty lock icon
    public static final SDFRectTexture LOCK_BODY = SDFRectTexture.of(0xFFEAEAEF)
            .setRadius(1.6f);
    public static final SDFRectTexture LOCK_SHACKLE = SDFRectTexture.of(0x00000000)
            .setBorderColor(0xFFEAEAEF).setRadius(3.0f).setStroke(1.25f);
    public static final SDFRectTexture LOCK_KEYHOLE = SDFRectTexture.of(0xAA1C2028)
            .setRadius(1.0f);

    // Recipe book overlay slots
    public static final SDFRectTexture OVERLAY_CRAFTABLE = SDFRectTexture.of(0x28FFFFFF)
            .setBorderColor(0x60FFFFFF).setRadius(4.5f).setStroke(0.75f);
    public static final SDFRectTexture OVERLAY_CRAFTABLE_HOVER = SDFRectTexture.of(0x40FFFFFF)
            .setBorderColor(0xAAFFFFFF).setRadius(4.5f).setStroke(0.9f);
    public static final SDFRectTexture OVERLAY_UNCRAFTABLE = SDFRectTexture.of(0x366B2024)
            .setBorderColor(0x66C95858).setRadius(4.5f).setStroke(0.75f);
    public static final SDFRectTexture OVERLAY_UNCRAFTABLE_HOVER = SDFRectTexture.of(0x4C8A282D)
            .setBorderColor(0xAAFF7A7A).setRadius(4.5f).setStroke(0.9f);

    // Recipe book slots
    public static final SDFRectTexture RECIPE_CRAFTABLE = SDFRectTexture.of(0x22FFFFFF)
            .setBorderColor(0x55FFFFFF).setRadius(5.0f).setStroke(0.85f);
    public static final SDFRectTexture RECIPE_CRAFTABLE_HOVER = SDFRectTexture.of(0x3CFFFFFF)
            .setBorderColor(0x99FFFFFF).setRadius(5.0f).setStroke(1.0f);
    public static final SDFRectTexture RECIPE_UNCRAFTABLE = SDFRectTexture.of(0x28381418)
            .setBorderColor(0x66FF6666).setRadius(5.0f).setStroke(0.8f);
    public static final SDFRectTexture RECIPE_UNCRAFTABLE_HOVER = SDFRectTexture.of(0x424E1C22)
            .setBorderColor(0xAAFF7777).setRadius(5.0f).setStroke(1.0f);

    // Selection list scrollbar
    public static final SDFRectTexture LIST_SCROLL_TRACK = SDFRectTexture.of(0x1CFFFFFF)
            .setRadius(2.0f);
    public static final SDFRectTexture LIST_SCROLL_THUMB = SDFRectTexture.of(0x66FFFFFF)
            .setBorderColor(0x44FFFFFF).setRadius(2.0f).setStroke(0.5f);

    // Slider handle
    public static final SDFRectTexture SLIDER_HANDLE_IDLE = SDFRectTexture.of(0x55FFFFFF)
            .setBorderColor(0xAAFFFFFF).setRadius(4.0f).setStroke(0.75f);
    public static final SDFRectTexture SLIDER_HANDLE_HOVER = SDFRectTexture.of(0x88FFFFFF)
            .setBorderColor(0xEEFFFFFF).setRadius(4.0f).setStroke(0.9f);

    // Recipe book filter button
    public static final SDFRectTexture FILTER_OFF = SDFRectTexture.of(0x28381418)
            .setBorderColor(0x66FF6666).setRadius(4.5f).setStroke(0.8f);
    public static final SDFRectTexture FILTER_ON = SDFRectTexture.of(0x28183B2E)
            .setBorderColor(0x8834D399).setRadius(4.5f).setStroke(0.85f);

    private GlassTextures() {
    }
}
