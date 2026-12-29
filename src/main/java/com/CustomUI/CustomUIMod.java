package com.CustomUI;

import com.CustomUI.ui.ControlPanelUI;
import com.lowdragmc.lowdraglib2.gui.factory.PlayerUIMenuType;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

@Mod("customui")
public class CustomUIMod {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String MOD_ID = "customui";

    public CustomUIMod(IEventBus modBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.registerConfigScreen(modContainer);
        }

        PlayerUIMenuType.register(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "control_panel"),
                player -> new ControlPanelUI()
        );
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        var dispatcher = event.getDispatcher();
        dispatcher.register(
                net.minecraft.commands.Commands.literal("customui")
                        .requires(source -> source.hasPermission(0))
                        .then(net.minecraft.commands.Commands.literal("panel")
                                .executes(context -> {
                                    var player = context.getSource().getPlayerOrException();
                                    if (PlayerUIMenuType.openUI(player,
                                            ResourceLocation.fromNamespaceAndPath(MOD_ID, "control_panel"))) {
                                        return 1;
                                    }
                                    return 0;
                                })
                        )
        );
    }
}
