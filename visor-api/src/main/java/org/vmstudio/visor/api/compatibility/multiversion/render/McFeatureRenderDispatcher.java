package org.vmstudio.visor.api.compatibility.multiversion.render;

import net.minecraft.client.Minecraft;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;
import org.vmstudio.visor.api.compatibility.multiversion.framework.MultiversionLib;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderTarget;
//? if >=1.21.9 {
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
//?}
//? if >=26.3 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import java.util.Optional;
import java.util.OptionalDouble;
//?}

/**
 * Cross-version bridge for a private submit queue, drawn apart from vanilla's
 */
@Bridge
public final class McFeatureRenderDispatcher {
    private McFeatureRenderDispatcher() {
    }

    //? if >=1.21.9 {
    private static SubmitNodeStorage storage;
    private static FeatureRenderDispatcher dispatcher;
    //?}
    //? if >=26.2 {
    private static RenderBuffers buffers;
    //?}

    //? if >=1.21.9 {
    private static void create() {
        Minecraft minecraft = Minecraft.getInstance();
        storage = new SubmitNodeStorage();
        //? if >=26.2 {
        buffers = new RenderBuffers(1);
        dispatcher = new FeatureRenderDispatcher(buffers, minecraft.getModelManager(), minecraft.getAtlasManager(),
                minecraft.font, minecraft.gameRenderer.gameRenderState());
        //?} elif >=26.1 {
        /*RenderBuffers shared = minecraft.renderBuffers();
        dispatcher = new FeatureRenderDispatcher(storage, minecraft.getModelManager(), shared.bufferSource(),
                minecraft.getAtlasManager(), shared.outlineBufferSource(), shared.crumblingBufferSource(),
                minecraft.font, minecraft.gameRenderer.getGameRenderState());
        *///?} else {
        /*RenderBuffers shared = minecraft.renderBuffers();
        dispatcher = new FeatureRenderDispatcher(storage, minecraft.getBlockRenderer(), shared.bufferSource(),
                minecraft.getAtlasManager(), shared.outlineBufferSource(), shared.crumblingBufferSource(),
                minecraft.font);
        *///?}
    }

    public static SubmitNodeCollector collector() {
        if (dispatcher == null) {
            create();
        }
        return storage;
    }
    //?}

    public static void render() {
        //? if >=26.3 {
        if (dispatcher != null) {
            RenderTarget target = McRenderTarget.writeTarget();
            try (FeatureRenderDispatcher.PreparedFrame frame = dispatcher.prepareFrame(storage);
                 RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                         () -> MultiversionLib.MOD_ID + " features", target.getColorTextureView(), Optional.empty(),
                         target.getDepthTextureView(), OptionalDouble.empty())) {
                RenderSystem.bindDefaultUniforms(pass);
                FeatureRenderDispatcher.renderAllFeatures(pass, frame);
            }
        }
        //?} elif >=26.2 {
        /*if (dispatcher != null) {
            dispatcher.renderAllFeatures(storage);
        }
        *///?} elif >=1.21.9 {
        /*if (dispatcher != null) {
            dispatcher.renderAllFeatures();
        }
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
        *///?} else {
        /*Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
        *///?}
    }

    public static void endFrame() {
        //? if >=26.2 {
        if (buffers != null) {
            buffers.endFrame();
        }
        //?} elif >=1.21.9 {
        /*if (dispatcher != null) {
            storage.endFrame();
            dispatcher.endFrame();
        }
        *///?}
    }

    public static void close() {
        //? if >=26.2 {
        if (dispatcher != null) {
            dispatcher.close();
            buffers.close();
            dispatcher = null;
            buffers = null;
            storage = null;
        }
        //?} elif >=1.21.9 {
        /*if (dispatcher != null) {
            dispatcher.close();
            dispatcher = null;
            storage = null;
        }
        *///?}
    }
}
