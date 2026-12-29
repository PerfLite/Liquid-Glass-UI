package com.CustomUI.ui;

import com.CustomUI.CustomUIConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

@OnlyIn(Dist.CLIENT)
public class CustomConfigScreen extends Screen {

    private static final Component TITLE = Component.translatable("customui.config.title");
    private static final int WIDGET_WIDTH = 220;
    private static final int WIDGET_HEIGHT = 20;
    private static final int ROW_SPACING = 26;
    private static final int TITLE_COLOR = 0xFFFFFFFF;

    @Nullable
    private final Screen parent;

    public CustomConfigScreen(@Nullable Screen parent) {
        super(TITLE);
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2 - WIDGET_WIDTH / 2;
        int startY = this.height / 2 - 28;

        // Slot style toggle button
        this.addRenderableWidget(Button.builder(
                slotStyleLabel(),
                btn -> {
                    CustomUIConfig.cycleSlotStyle();
                    btn.setMessage(slotStyleLabel());
                }
        ).bounds(centerX, startY, WIDGET_WIDTH, WIDGET_HEIGHT).build());

        // Live frosted blur radius slider (0 = clear transparent glass, 1..20 = blur strength)
        float initialNorm = (CustomUIConfig.getBlurRadius() - CustomUIConfig.MIN_BLUR_RADIUS)
                / (CustomUIConfig.MAX_BLUR_RADIUS - CustomUIConfig.MIN_BLUR_RADIUS);
        this.addRenderableWidget(new AbstractSliderButton(
                centerX, startY + ROW_SPACING, WIDGET_WIDTH, WIDGET_HEIGHT,
                blurLabel(CustomUIConfig.getBlurRadius()), initialNorm
        ) {
            @Override
            protected void updateMessage() {
                this.setMessage(blurLabel(CustomUIConfig.getBlurRadius()));
            }

            @Override
            protected void applyValue() {
                float radius = CustomUIConfig.MIN_BLUR_RADIUS
                        + (float) this.value * (CustomUIConfig.MAX_BLUR_RADIUS - CustomUIConfig.MIN_BLUR_RADIUS);
                CustomUIConfig.setBlurRadius(radius);
            }
        });

        // Done button
        this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_DONE,
                btn -> this.onClose()
        ).bounds(centerX, startY + ROW_SPACING * 2 + 12, WIDGET_WIDTH, WIDGET_HEIGHT).build());
    }

    private static Component slotStyleLabel() {
        return Component.translatable(
                "customui.config.slot_style",
                Component.translatable(CustomUIConfig.getSlotStyle().getTranslationKey())
        );
    }

    private static Component blurLabel(float radius) {
        int value = Math.round(radius);
        return value <= 0
                ? Component.translatable("customui.config.blur.off")
                : Component.translatable("customui.config.blur", value);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 54, TITLE_COLOR);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(this.parent);
    }
}
