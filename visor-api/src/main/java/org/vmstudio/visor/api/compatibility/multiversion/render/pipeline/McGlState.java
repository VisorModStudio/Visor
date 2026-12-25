package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL14;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;
import org.vmstudio.visor.api.compatibility.multiversion.framework.MultiversionLib;
import org.vmstudio.visor.api.compatibility.multiversion.render.device.McGpuDevice;
//? if >=1.21.5 {
import com.mojang.renderpearl.backend.opengl.GlStateManager;
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager;
*///?}
//? if >=1.21.6 {
import com.mojang.blaze3d.buffers.Std140Builder;
import org.lwjgl.system.MemoryStack;
//?}

/**
 * Cross-version bridge over the global GL state of the render engine
 */
@Bridge
public final class McGlState {
    private McGlState() {
    }

    //? if >=1.21.6 {
    private static final Vector4f SHADER_COLOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final McUniformRing LIGHTS = new McUniformRing(MultiversionLib.MOD_ID + " lights", 32, 4);
    private static float shaderGameTime;
    //?}

    // ------- BLEND -------

    public static void enableBlend() {
        //? if >=26.2 {
        if (McGpuDevice.isOpenGl()) {
            GlStateManager._enableBlend(0);
        }
        //?} elif >=1.21.5 {
        /*GlStateManager._enableBlend();
        *///?} else {
        /*RenderSystem.enableBlend();
        *///?}
    }

    public static void disableBlend() {
        //? if >=26.2 {
        if (McGpuDevice.isOpenGl()) {
            GlStateManager._disableBlend(0);
        }
        //?} elif >=1.21.5 {
        /*GlStateManager._disableBlend();
        *///?} else {
        /*RenderSystem.disableBlend();
        *///?}
    }

    public static void defaultBlendFunc() {
        //? if >=1.21.5 {
        blendFuncSeparate(McBlendFactor.SRC_ALPHA, McBlendFactor.ONE_MINUS_SRC_ALPHA, McBlendFactor.ONE, McBlendFactor.ZERO);
        //?} else {
        /*RenderSystem.defaultBlendFunc();
        *///?}
    }

    public static void blendFunc(McBlendFactor source, McBlendFactor destination) {
        //? if >=1.21.5 {
        blendFuncSeparate(source, destination, source, destination);
        //?} else {
        /*RenderSystem.blendFunc(source.glValue, destination.glValue);
        *///?}
    }

    public static void blendFuncSeparate(McBlendFactor sourceRgb, McBlendFactor destinationRgb,
                                         McBlendFactor sourceAlpha, McBlendFactor destinationAlpha) {
        blendFuncSeparate(sourceRgb.glValue, destinationRgb.glValue,
                sourceAlpha.glValue, destinationAlpha.glValue);
    }

    public static void blendFuncSeparate(int sourceRgb, int destinationRgb,
                                         int sourceAlpha, int destinationAlpha) {
        //? if >=1.21.5 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GlStateManager._blendFuncSeparate(sourceRgb, destinationRgb, sourceAlpha, destinationAlpha);
        //?} else {
        /*RenderSystem.blendFuncSeparate(sourceRgb, destinationRgb, sourceAlpha, destinationAlpha);
        *///?}
    }

    public static void blendEquation(int mode) {
        //? if >=1.21.5 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GL14.glBlendEquation(mode);
        //?} else {
        /*RenderSystem.blendEquation(mode);
        *///?}
    }

    // ------- DEPTH -------

    public static void enableDepthTest() {
        //? if >=1.21.5 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GlStateManager._enableDepthTest();
        //?} else {
        /*RenderSystem.enableDepthTest();
        *///?}
    }

    public static void disableDepthTest() {
        //? if >=1.21.5 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GlStateManager._disableDepthTest();
        //?} else {
        /*RenderSystem.disableDepthTest();
        *///?}
    }

    public static void depthMask(boolean write) {
        //? if >=1.21.5 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GlStateManager._depthMask(write);
        //?} else {
        /*RenderSystem.depthMask(write);
        *///?}
    }

    public static void depthFunc(int function) {
        //? if >=1.21.5 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GlStateManager._depthFunc(function);
        //?} else {
        /*RenderSystem.depthFunc(function);
        *///?}
    }

    // ------- CULL -------

    public static void enableCull() {
        //? if >=1.21.5 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GlStateManager._enableCull();
        //?} else {
        /*RenderSystem.enableCull();
        *///?}
    }

    public static void disableCull() {
        //? if >=1.21.5 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GlStateManager._disableCull();
        //?} else {
        /*RenderSystem.disableCull();
        *///?}
    }

    // ------- COLOR -------

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        //? if >=26.1 {
        if (!McGpuDevice.isOpenGl()) {
            return;
        }
        GlStateManager._colorMask((red ? com.mojang.renderpearl.api.pipeline.ColorTargetState.WRITE_RED : 0)
                | (green ? com.mojang.renderpearl.api.pipeline.ColorTargetState.WRITE_GREEN : 0)
                | (blue ? com.mojang.renderpearl.api.pipeline.ColorTargetState.WRITE_BLUE : 0)
                | (alpha ? com.mojang.renderpearl.api.pipeline.ColorTargetState.WRITE_ALPHA : 0));
        //?} elif >=1.21.5 {
        /*GlStateManager._colorMask(red, green, blue, alpha);
        *///?} else {
        /*RenderSystem.colorMask(red, green, blue, alpha);
        *///?}
    }

    // ------- CLEARING -------

    //? if >=1.21.5 {
    private static int clearColor;
    private static double clearDepth = 1.0;
    //?}

    public static void clear(int mask) {
        //? if >=1.21.5 {
        McRenderTarget.clearWriteTarget(mask, clearColor, clearDepth);
        //?} elif >=1.21.2 {
        /*RenderSystem.clear(mask);
        *///?} else {
        /*RenderSystem.clear(mask, net.minecraft.client.Minecraft.ON_OSX);
        *///?}
    }

    public static void clearColor(float red, float green, float blue, float alpha) {
        //? if >=1.21.5 {
        clearColor = McRenderTarget.argb(red, green, blue, alpha);
        //?} else {
        /*RenderSystem.clearColor(red, green, blue, alpha);
        *///?}
    }

    public static void clearDepth(double depth) {
        //? if >=1.21.5 {
        clearDepth = depth;
        //?} else {
        /*RenderSystem.clearDepth(depth);
        *///?}
    }

    // ------- SHADER STATE -------

    public static void setShaderColor(float red, float green, float blue, float alpha) {
        //? if >=1.21.6 {
        SHADER_COLOR.set(red, green, blue, alpha);
        //?} else {
        /*RenderSystem.setShaderColor(red, green, blue, alpha);
        *///?}
    }

    public static Vector4f shaderColor() {
        //? if >=1.21.6 {
        return new Vector4f(SHADER_COLOR);
        //?} else {
        /*float[] color = RenderSystem.getShaderColor();
        return new Vector4f(color[0], color[1], color[2], color[3]);
        *///?}
    }

    public static void setShaderLights(Vector3f light0, Vector3f light1) {
        //? if >=1.21.6 {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            RenderSystem.setShaderLights(LIGHTS.write(
                    Std140Builder.onStack(stack, LIGHTS.blockSize()).putVec3(light0).putVec3(light1).get()));
        }
        //?} else {
        /*RenderSystem.setShaderLights(light0, light1);
        *///?}
    }

    public static void setShaderGameTime(long tickTime, float partialTick) {
        //? if >=1.21.6 {
        shaderGameTime = (tickTime % 24000L + partialTick) / 24000.0F;
        //?} else {
        /*RenderSystem.setShaderGameTime(tickTime, partialTick);
        *///?}
    }

    public static void setShaderGameTime(float gameTime) {
        //? if >=1.21.6 {
        shaderGameTime = gameTime;
        //?} else {
        /*RenderSystem.setShaderGameTime(0L, gameTime * 24000.0F);
        *///?}
    }

    public static float shaderGameTime() {
        //? if >=1.21.6 {
        return shaderGameTime;
        //?} else {
        /*return RenderSystem.getShaderGameTime();
        *///?}
    }

    // ------- TEXTURES -------

    public static void setShaderTexture(int unit, Identifier texture) {
        //? if >=1.21.11 {
        McShaderTexture.setUnit(unit, McShaderTexture.of(texture));
        //?} elif >=1.21.6 {
        /*RenderSystem.setShaderTexture(unit, net.minecraft.client.Minecraft.getInstance()
                .getTextureManager().getTexture(texture).getTextureView());
        *///?} elif >=1.21.5 {
        /*RenderSystem.setShaderTexture(unit, net.minecraft.client.Minecraft.getInstance()
                .getTextureManager().getTexture(texture).getTexture());
        *///?} elif >=1.21.2 {
        /*RenderSystem.setShaderTexture(unit, texture);
        *///?} else {
        /*net.minecraft.client.Minecraft.getInstance().getTextureManager().bindForSetup(texture);
        RenderSystem.setShaderTexture(unit, texture);
        *///?}
    }

    public static void setShaderTexture(int unit, RenderTarget target) {
        //? if >=1.21.11 {
        McShaderTexture.setUnit(unit, McShaderTexture.color(target));
        //?} elif >=1.21.6 {
        /*RenderSystem.setShaderTexture(unit, target.getColorTextureView());
        *///?} elif >=1.21.5 {
        /*RenderSystem.setShaderTexture(unit, target.getColorTexture());
        *///?} else {
        /*RenderSystem.setShaderTexture(unit, target.getColorTextureId());
        *///?}
    }

    public static void clearShaderTexture(int unit) {
        //? if >=1.21.11 {
        McShaderTexture.setUnit(unit, null);
        //?} elif >=1.21.5 {
        /*RenderSystem.setShaderTexture(unit, null);
        *///?} else {
        /*RenderSystem.setShaderTexture(unit, 0);
        *///?}
    }

    public static void turnOnLightLayer() {
        //? if >=26.1 {
        McShaderTexture.setUnit(2, new McShaderTexture(
                net.minecraft.client.Minecraft.getInstance().gameRenderer.levelLightmap(),
                RenderSystem.getSamplerCache().getClampToEdge(com.mojang.renderpearl.api.textures.FilterMode.LINEAR)));
        //?} elif >=1.21.11 {
        /*McShaderTexture.setUnit(2, new McShaderTexture(
                net.minecraft.client.Minecraft.getInstance().gameRenderer.lightTexture().getTextureView(),
                RenderSystem.getSamplerCache().getClampToEdge(com.mojang.blaze3d.textures.FilterMode.LINEAR)));
        *///?} else {
        /*net.minecraft.client.Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
        *///?}
    }

    public static void turnOffLightLayer() {
        //? if >=1.21.11 {
        McShaderTexture.setUnit(2, null);
        //?} else {
        /*net.minecraft.client.Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
        *///?}
    }

    // ------- THREAD -------

    public static void assertOnRenderThreadOrInit() {
        //? if >=1.21.5 {
        RenderSystem.assertOnRenderThread();
        //?} else {
        /*RenderSystem.assertOnRenderThreadOrInit();
        *///?}
    }
}
