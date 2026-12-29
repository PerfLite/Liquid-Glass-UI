package com.CustomUI.ui;

import com.CustomUI.ClientSetup;
import com.CustomUI.CustomUIConfig;
import com.lowdragmc.lowdraglib2.gui.texture.SDFRectTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.io.IOException;

/**
 * Renders frosted-glass rounded panels powered by Minecraft's native two-pass
 * Gaussian blur post-processing chain ({@code minecraft:shaders/post/blur.json}).
 */
@OnlyIn(Dist.CLIENT)
public final class LiquidGlassRenderer {

    private static final ResourceLocation VANILLA_BLUR_SHADER =
            ResourceLocation.withDefaultNamespace("shaders/post/blur.json");

    public static final float DEFAULT_BLUR_RADIUS = 10.0f;
    public static final float DEFAULT_BORDER_WIDTH = 1.2f;

    public static final float DEFAULT_TINT_R = 0.086f;
    public static final float DEFAULT_TINT_G = 0.086f;
    public static final float DEFAULT_TINT_B = 0.102f;
    public static final float DEFAULT_TINT_A = 0.62f;

    public static final float DEFAULT_BORDER_R = 1.0f;
    public static final float DEFAULT_BORDER_G = 1.0f;
    public static final float DEFAULT_BORDER_B = 1.0f;
    public static final float DEFAULT_BORDER_A = 0.36f;

    private static final int FALLBACK_BG_COLOR = 0xE016161A;
    private static final int FALLBACK_BORDER_COLOR = 0x66FFFFFF;

    private static TextureTarget blurTarget;
    private static PostChain blurChain;
    private static int cachedWidth = -1;
    private static int cachedHeight = -1;
    private static boolean initFailed = false;

    private LiquidGlassRenderer() {
    }

    private static boolean ensureResources(int width, int height) {
        if (initFailed) {
            return false;
        }
        try {
            if (blurTarget == null || blurChain == null) {
                var mc = Minecraft.getInstance();
                blurTarget = new TextureTarget(width, height, false, Minecraft.ON_OSX);
                blurTarget.setFilterMode(GL11.GL_LINEAR);
                blurChain = new PostChain(
                        mc.getTextureManager(),
                        mc.getResourceManager(),
                        blurTarget,
                        VANILLA_BLUR_SHADER
                );
                blurChain.resize(width, height);
                cachedWidth = width;
                cachedHeight = height;
            } else if (cachedWidth != width || cachedHeight != height) {
                blurTarget.resize(width, height, Minecraft.ON_OSX);
                blurTarget.setFilterMode(GL11.GL_LINEAR);
                blurChain.resize(width, height);
                cachedWidth = width;
                cachedHeight = height;
            }
            return true;
        } catch (IOException | RuntimeException e) {
            initFailed = true;
            return false;
        }
    }

    /**
     * Copies the current main framebuffer into an offscreen target and runs
     * Minecraft's native blur {@link PostChain} on it.
     *
     * @return {@code true} if the blurred backdrop is ready for {@link #drawCaptured}
     */
    public static boolean captureAndBlur(GuiGraphics graphics, float partialTick, float blurRadius) {
        if (ClientSetup.liquidGlassShader == null) {
            return false;
        }

        graphics.flush();

        RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
        int fbWidth = mainTarget.width;
        int fbHeight = mainTarget.height;
        if (fbWidth <= 0 || fbHeight <= 0 || !ensureResources(fbWidth, fbHeight)) {
            return false;
        }

        // Blit current screen contents into the dedicated blur framebuffer
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, mainTarget.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, blurTarget.frameBufferId);
        GlStateManager._glBlitFrameBuffer(
                0, 0, fbWidth, fbHeight,
                0, 0, fbWidth, fbHeight,
                GL11.GL_COLOR_BUFFER_BIT,
                GL11.GL_NEAREST
        );

        // Run Minecraft's native 2-pass separable Gaussian blur using the configured radius
        float effectiveRadius = CustomUIConfig.getBlurRadius();
        if (effectiveRadius > 0.05f) {
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            blurChain.setUniform("Radius", effectiveRadius);
            blurChain.process(partialTick);
        }

        // Restore the main render target and viewport
        mainTarget.bindWrite(true);
        return true;
    }

    /**
     * Draws a rounded frosted-glass panel sampling the most recently captured blur target.
     */
    public static void drawCaptured(
            GuiGraphics graphics,
            float x, float y, float width, float height,
            float radius, float borderWidth,
            float tintR, float tintG, float tintB, float tintA,
            float borderR, float borderG, float borderB, float borderA
    ) {
        var shader = ClientSetup.liquidGlassShader;
        if (shader == null || blurTarget == null) {
            drawFallback(graphics, x, y, width, height, radius, borderWidth);
            return;
        }

        int texId = blurTarget.getColorTextureId();

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, texId);
        shader.setSampler("Sampler0", texId);

        var uScreenSize = shader.getUniform("U_ScreenSize");
        if (uScreenSize != null) uScreenSize.set((float) cachedWidth, (float) cachedHeight);

        var uSize = shader.getUniform("U_Size");
        if (uSize != null) uSize.set(width, height);

        var uRadius = shader.getUniform("U_Radius");
        if (uRadius != null) uRadius.set(radius);

        var uBorderWidth = shader.getUniform("U_BorderWidth");
        if (uBorderWidth != null) uBorderWidth.set(borderWidth);

        var uTint = shader.getUniform("U_TintColor");
        if (uTint != null) uTint.set(tintR, tintG, tintB, tintA);

        var uBorderColor = shader.getUniform("U_BorderColor");
        if (uBorderColor != null) uBorderColor.set(borderR, borderG, borderB, borderA);

        Matrix4f pose = graphics.pose().last().pose();
        var buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(pose, x, y + height, 0).setUv(0.0f, 1.0f).setColor(255, 255, 255, 255);
        buffer.addVertex(pose, x + width, y + height, 0).setUv(1.0f, 1.0f).setColor(255, 255, 255, 255);
        buffer.addVertex(pose, x + width, y, 0).setUv(1.0f, 0.0f).setColor(255, 255, 255, 255);
        buffer.addVertex(pose, x, y, 0).setUv(0.0f, 0.0f).setColor(255, 255, 255, 255);
        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    /**
     * Captures the backdrop, blurs it with Minecraft's native blur pass, and draws a frosted panel.
     */
    public static void draw(
            GuiGraphics graphics,
            float x, float y, float width, float height,
            float radius, float partialTick
    ) {
        if (captureAndBlur(graphics, partialTick, DEFAULT_BLUR_RADIUS)) {
            drawCaptured(
                    graphics, x, y, width, height,
                    radius, DEFAULT_BORDER_WIDTH,
                    DEFAULT_TINT_R, DEFAULT_TINT_G, DEFAULT_TINT_B, DEFAULT_TINT_A,
                    DEFAULT_BORDER_R, DEFAULT_BORDER_G, DEFAULT_BORDER_B, DEFAULT_BORDER_A
            );
        } else {
            drawFallback(graphics, x, y, width, height, radius, DEFAULT_BORDER_WIDTH);
        }
    }

    private static void drawFallback(
            GuiGraphics graphics,
            float x, float y, float width, float height,
            float radius, float borderWidth
    ) {
        SDFRectTexture.of(FALLBACK_BG_COLOR)
                .setRadius(radius)
                .setBorderColor(FALLBACK_BORDER_COLOR)
                .setStroke(borderWidth)
                .draw(graphics, 0, 0, x, y, width, height, 0);
    }
}
