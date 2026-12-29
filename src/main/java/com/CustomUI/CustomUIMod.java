package com.CustomUI;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("customui")
public class CustomUIMod {
    public static final String MOD_ID = "customui";

    public CustomUIMod(IEventBus modBus, ModContainer modContainer) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.registerConfigScreen(modContainer);
        }
    }
}
