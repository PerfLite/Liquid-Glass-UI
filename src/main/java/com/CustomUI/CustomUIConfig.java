package com.CustomUI;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Client-side JSON configuration for CustomUI visual preferences.
 */
@OnlyIn(Dist.CLIENT)
public final class CustomUIConfig {

    public enum SlotStyle {
        ETCHED("customui.config.slot_style.etched"),
        ADAPTIVE("customui.config.slot_style.adaptive");

        private final String translationKey;

        SlotStyle(String translationKey) {
            this.translationKey = translationKey;
        }

        public String getTranslationKey() {
            return translationKey;
        }

        public SlotStyle next() {
            SlotStyle[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }

    public static final float MIN_BLUR_RADIUS = 0.0f;
    public static final float MAX_BLUR_RADIUS = 20.0f;
    public static final float DEFAULT_BLUR_RADIUS = 10.0f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE_NAME = "customui-client.json";

    private static ConfigData data;

    private static final class ConfigData {
        String slotStyle = SlotStyle.ETCHED.name();
        float blurRadius = DEFAULT_BLUR_RADIUS;
    }

    private CustomUIConfig() {
    }

    private static Path getConfigPath() {
        return Minecraft.getInstance().gameDirectory.toPath()
                .resolve("config")
                .resolve(CONFIG_FILE_NAME);
    }

    private static void ensureLoaded() {
        if (data != null) {
            return;
        }
        data = new ConfigData();
        Path path = getConfigPath();
        if (Files.exists(path)) {
            try {
                ConfigData loaded = GSON.fromJson(Files.readString(path), ConfigData.class);
                if (loaded != null && loaded.slotStyle != null) {
                    data = loaded;
                }
            } catch (IOException | RuntimeException ignored) {
                // Fall back to defaults if the config file is malformed
            }
        }
    }

    private static void save() {
        Path path = getConfigPath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(data));
        } catch (IOException ignored) {
        }
    }

    public static SlotStyle getSlotStyle() {
        ensureLoaded();
        try {
            return SlotStyle.valueOf(data.slotStyle);
        } catch (IllegalArgumentException e) {
            return SlotStyle.ETCHED;
        }
    }

    public static void setSlotStyle(SlotStyle style) {
        ensureLoaded();
        data.slotStyle = style.name();
        save();
    }

    public static SlotStyle cycleSlotStyle() {
        SlotStyle next = getSlotStyle().next();
        setSlotStyle(next);
        return next;
    }

    public static float getBlurRadius() {
        ensureLoaded();
        return Math.clamp(data.blurRadius, MIN_BLUR_RADIUS, MAX_BLUR_RADIUS);
    }

    public static void setBlurRadius(float radius) {
        ensureLoaded();
        data.blurRadius = Math.clamp(Math.round(radius), MIN_BLUR_RADIUS, MAX_BLUR_RADIUS);
        save();
    }
}
