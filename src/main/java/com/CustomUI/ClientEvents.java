package com.CustomUI;

import com.CustomUI.ui.CustomAnvilScreen;
import com.CustomUI.ui.CustomBeaconScreen;
import com.CustomUI.ui.CustomBrewingScreen;
import com.CustomUI.ui.CustomCartographyScreen;
import com.CustomUI.ui.CustomChestScreen;
import com.CustomUI.ui.CustomConfigScreen;
import com.CustomUI.ui.CustomCrafterScreen;
import com.CustomUI.ui.CustomCraftingScreen;
import com.CustomUI.ui.CustomEnchantmentScreen;
import com.CustomUI.ui.CustomFurnaceScreen;
import com.CustomUI.ui.CustomGenericContainerScreen;
import com.CustomUI.ui.CustomGrindstoneScreen;
import com.CustomUI.ui.CustomHorseInventoryScreen;
import com.CustomUI.ui.CustomInventoryScreen;
import com.CustomUI.ui.CustomLoomScreen;
import com.CustomUI.ui.CustomMerchantScreen;
import com.CustomUI.ui.CustomSmithingScreen;
import com.CustomUI.ui.CustomStonecutterScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.recipebook.BlastingRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SmeltingRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SmokingRecipeBookComponent;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = CustomUIMod.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    private static final int EFFECT_PANEL_GAP = 8;
    private static final int SLOT_STYLE_BTN_WIDTH = 152;
    private static final int SLOT_STYLE_BTN_HEIGHT = 20;
    private static final int CONFIG_BTN_BOTTOM_OFFSET = 54;

    @SubscribeEvent
    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        // In menus without a loaded world, blur is captured right after renderPanorama()
        if (Minecraft.getInstance().level != null
                && com.CustomUI.ui.CustomUITheme.isGlassMenuScreen(event.getScreen())) {
            com.CustomUI.ui.LiquidGlassRenderer.captureAndBlur(
                    event.getGuiGraphics(),
                    event.getPartialTick(),
                    com.CustomUI.ui.LiquidGlassRenderer.DEFAULT_BLUR_RADIUS
            );
        }
    }

    @SubscribeEvent
    public static void onScreenInitPost(ScreenEvent.Init.Post event) {
        var screen = event.getScreen();
        if (!(screen instanceof OptionsScreen)) {
            return;
        }
        int btnX = (screen.width - SLOT_STYLE_BTN_WIDTH) / 2;
        int btnY = screen.height - CONFIG_BTN_BOTTOM_OFFSET;
        Button configBtn = new Button(
                btnX, btnY, SLOT_STYLE_BTN_WIDTH, SLOT_STYLE_BTN_HEIGHT,
                Component.translatable("customui.config.button"),
                btn -> Minecraft.getInstance().setScreen(new CustomConfigScreen(screen)),
                narration -> narration.get()
        ) {
            @Override
            protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                // Keep centered after GUI scale or window resize when OptionsScreen repositions widgets without re-running init
                this.setX((screen.width - this.width) / 2);
                this.setY(screen.height - CONFIG_BTN_BOTTOM_OFFSET);
                super.renderWidget(graphics, mouseX, mouseY, partialTick);
            }
        };
        event.addListener(configBtn);
    }

    @SubscribeEvent
    public static void onRenderInventoryMobEffects(ScreenEvent.RenderInventoryMobEffects event) {
        // Push status effect cards clear of the frosted panel border
        event.addHorizontalOffset(EFFECT_PANEL_GAP);
    }

    @SubscribeEvent
    public static void onRenderGuiLayer(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
        var mc = Minecraft.getInstance();
        var name = event.getName();
        // Hide crosshair whenever any screen is open
        if (mc.screen != null && name.equals(
                net.neoforged.neoforge.client.gui.VanillaGuiLayers.CROSSHAIR)) {
            event.setCanceled(true);
            return;
        }
        // Hide survival status bars and hotbar behind glass menu screens
        if (mc.screen != null && com.CustomUI.ui.CustomUITheme.isGlassMenuScreen(mc.screen)) {
            if (name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.PLAYER_HEALTH)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.FOOD_LEVEL)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.ARMOR_LEVEL)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.AIR_LEVEL)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.EXPERIENCE_BAR)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.EXPERIENCE_LEVEL)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.VEHICLE_HEALTH)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.JUMP_METER)
                    || name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.SELECTED_ITEM_NAME)) {
                event.setCanceled(true);
                return;
            }
        }
        // Replace vanilla hotbar with our frosted glass hotbar
        if (mc.level != null && !mc.options.hideGui
                && name.equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR)) {
            event.setCanceled(true);
            com.CustomUI.ui.CustomHotbarRenderer.render(
                    event.getGuiGraphics(),
                    event.getPartialTick().getGameTimeDeltaPartialTick(true)
            );
            return;
        }
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        var screen = event.getNewScreen();
        var mc = Minecraft.getInstance();

        // Vanilla TitleScreen and PauseScreen are kept for GUI scale and mod button compatibility;
        // widgets receive frosted glass styling via CustomButtonMixin and CustomUITheme.isGlassMenuScreen.

        var player = mc.player;
        if (!(screen instanceof AbstractContainerScreen<?> abstractScreen)) return;
        if (player == null) return;

        var playerInv = player.getInventory();
        var title = screen.getTitle();

        var menu = abstractScreen.getMenu();
        if (menu instanceof ChestMenu chestMenu) {
            event.setNewScreen(new CustomChestScreen(chestMenu, playerInv, title));
        } else if (menu instanceof AbstractFurnaceMenu furnaceMenu) {
            var recipeBook = menu instanceof SmokerMenu
                    ? new SmokingRecipeBookComponent()
                    : menu instanceof BlastFurnaceMenu
                    ? new BlastingRecipeBookComponent()
                    : new SmeltingRecipeBookComponent();
            event.setNewScreen(new CustomFurnaceScreen(furnaceMenu, recipeBook, playerInv, title));
        } else if (menu instanceof CraftingMenu craftingMenu) {
            event.setNewScreen(new CustomCraftingScreen(craftingMenu, playerInv, title));
        } else if (menu instanceof ShulkerBoxMenu shulkerMenu) {
            event.setNewScreen(new CustomGenericContainerScreen(shulkerMenu, playerInv, title, 166, 27));
        } else if (menu instanceof DispenserMenu dispenserMenu) {
            event.setNewScreen(new CustomGenericContainerScreen(dispenserMenu, playerInv, title, 166, 9));
        } else if (menu instanceof HopperMenu hopperMenu) {
            event.setNewScreen(new CustomGenericContainerScreen(hopperMenu, playerInv, title, 133, 5));
        } else if (menu instanceof AnvilMenu anvilMenu) {
            event.setNewScreen(new CustomAnvilScreen(anvilMenu, playerInv, title));
        } else if (menu instanceof EnchantmentMenu enchantMenu) {
            event.setNewScreen(new CustomEnchantmentScreen(enchantMenu, playerInv, title));
        } else if (menu instanceof BrewingStandMenu brewingMenu) {
            event.setNewScreen(new CustomBrewingScreen(brewingMenu, playerInv, title));
        } else if (menu instanceof SmithingMenu smithingMenu) {
            event.setNewScreen(new CustomSmithingScreen(smithingMenu, playerInv, title));
        } else if (menu instanceof GrindstoneMenu grindstoneMenu) {
            event.setNewScreen(new CustomGrindstoneScreen(grindstoneMenu, playerInv, title));
        } else if (menu instanceof CartographyTableMenu cartographyMenu) {
            event.setNewScreen(new CustomCartographyScreen(cartographyMenu, playerInv, title));
        } else if (menu instanceof StonecutterMenu stonecutterMenu) {
            event.setNewScreen(new CustomStonecutterScreen(stonecutterMenu, playerInv, title));
        } else if (menu instanceof LoomMenu loomMenu) {
            event.setNewScreen(new CustomLoomScreen(loomMenu, playerInv, title));
        } else if (menu instanceof BeaconMenu beaconMenu) {
            event.setNewScreen(new CustomBeaconScreen(beaconMenu, playerInv, title));
        } else if (menu instanceof CrafterMenu crafterMenu) {
            event.setNewScreen(new CustomCrafterScreen(crafterMenu, playerInv, title));
        } else if (menu instanceof MerchantMenu merchantMenu) {
            event.setNewScreen(new CustomMerchantScreen(merchantMenu, playerInv, title));
        } else if (menu instanceof HorseInventoryMenu horseMenu
                && abstractScreen instanceof HorseInventoryScreen vanillaHorseScreen) {
            event.setNewScreen(new CustomHorseInventoryScreen(
                    horseMenu, playerInv, title, CustomHorseInventoryScreen.extractHorse(vanillaHorseScreen)
            ));
        } else if (menu instanceof InventoryMenu
                && !player.getAbilities().instabuild) {
            event.setNewScreen(new CustomInventoryScreen(player));
        }
    }
}
