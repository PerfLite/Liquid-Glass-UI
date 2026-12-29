package com.CustomUI.mixin;

import com.CustomUI.ui.CustomUITheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class CustomContainerScreenMixin<T extends AbstractContainerMenu> {

    @Unique
    private static final String CUSTOM_UI_PACKAGE = "com.CustomUI.ui";
    @Unique
    private static final float CUSTOMUI$HIGHLIGHT_INSET = 0.5f;

    @Redirect(
        method = "renderSlot",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"
        )
    )
    private void customui$roundQuickCraftFill(GuiGraphics graphics, int minX, int minY, int maxX, int maxY, int color) {
        Object self = this;
        if (CUSTOM_UI_PACKAGE.equals(self.getClass().getPackageName())
                || self instanceof CreativeModeInventoryScreen) {
            CustomUITheme.SLOT_HIGHLIGHT.draw(graphics, 0, 0, minX - 1, minY - 1, (maxX - minX) + 2, (maxY - minY) + 2, 0);
            return;
        }
        graphics.fill(minX, minY, maxX, maxY, color);
    }

    @Inject(
        method = "renderSlotHighlight(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;IIF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void customui$roundCreativeHoverHighlight(GuiGraphics graphics, Slot slot, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if ((Object) this instanceof CreativeModeInventoryScreen) {
            float size = CustomUITheme.SLOT_SIZE - CUSTOMUI$HIGHLIGHT_INSET * 2.0f;
            CustomUITheme.SLOT_HIGHLIGHT.draw(
                    graphics, mouseX, mouseY,
                    slot.x - 1.0f + CUSTOMUI$HIGHLIGHT_INSET,
                    slot.y - 1.0f + CUSTOMUI$HIGHLIGHT_INSET,
                    size, size,
                    partialTick
            );
            ci.cancel();
        }
    }
}
