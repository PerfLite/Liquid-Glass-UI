package com.CustomUI;

import com.CustomUI.ui.CustomConfigScreen;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.io.IOException;

@EventBusSubscriber(modid = CustomUIMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ClientSetup {
    public static ShaderInstance liquidGlassShader;
    public static ShaderInstance furnaceFxShader;

    public static void registerConfigScreen(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (modContainer, parent) -> new CustomConfigScreen(parent)
        );
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
            new ShaderInstance(
                event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(CustomUIMod.MOD_ID, "liquid_glass"),
                DefaultVertexFormat.POSITION_TEX_COLOR
            ),
            shader -> liquidGlassShader = shader
        );
        event.registerShader(
            new ShaderInstance(
                event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(CustomUIMod.MOD_ID, "furnace_fx"),
                DefaultVertexFormat.POSITION_TEX_COLOR
            ),
            shader -> furnaceFxShader = shader
        );
    }
}
