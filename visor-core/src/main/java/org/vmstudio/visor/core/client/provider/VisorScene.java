package org.vmstudio.visor.core.client.provider;

import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McGlState;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McProjection;
import org.vmstudio.visor.api.compatibility.multiversion.render.McGameRenderer;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McModelViewStack;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderTarget;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import me.phoenixra.atumvr.api.enums.EyeType;
import me.phoenixra.atumvr.api.rendering.AtumVRRenderContext;
import me.phoenixra.atumvr.api.rendering.AtumVRScene;
import me.phoenixra.atumvr.api.utils.GLUtils;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.api.client.render.VRRenderer;
import org.vmstudio.visor.core.client.render.context.RenderContext;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.debug.timings.DebugFramePart;
import org.vmstudio.visor.core.client.debug.timings.DebugFrameTimings;
import org.vmstudio.visor.core.client.render.VRShaders;
import org.vmstudio.visor.core.client.render.VRRenderState;
import org.vmstudio.visor.compatibility.ShaderCompatHelper;
import org.vmstudio.visor.core.client.render.camera.VRCameraEntitySwap;
import org.vmstudio.visor.core.client.render.camera.VRCameraOverlaps;
import org.vmstudio.visor.core.client.render.camera.VRGameCamera;
import org.vmstudio.visor.core.client.render.helpers.RenderStateHelper;
import org.jetbrains.annotations.NotNull;

import static org.vmstudio.visor.core.client.VisorClientImpl.*;


public class VisorScene implements AtumVRScene {

    @Getter
    private VRRenderer renderer;


    public VisorScene(VRRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void init() {

    }

    @Override
    public void render(@NotNull AtumVRRenderContext context) {

        var renderContext = (RenderContext) context;
        var profiler =  renderContext.profiler();
        DebugFrameTimings timings = ClientContext.renderer.getFrameTimings();

        McGlState.depthMask(true);
        McModelViewStack.apply();


        profiler.push("prepare VROverlays and cursor");
        ClientContext.overlayManager.prepareOverlaysAndCursor(
                context.partialTicks()
        );
        profiler.pop();

        profiler.push("VROverlay texturing");
        ClientContext.overlayManager.renderOverlayTextures(
                McMinecraftClient.profiler(),
                renderContext.partialTicks()
        );
        profiler.pop();
        timings.partEnded(DebugFramePart.GUI);

        ShaderCompatHelper.bridge().beginFrame(
                renderContext.partialTicks(),
                renderContext.nanoTime()
        );

        for (VRRenderPass renderPass : VRRenderState.getActivePasses()) {
            profiler.push("VR render pass: "+renderPass.name());

            renderPass(
                    renderPass,
                    renderContext
            );
            GLUtils.checkGLError("post VR render pass: " + renderPass.name());

            profiler.push("submit to GPU");
            RenderStateHelper.endRenderPass();
            if (renderPass.isEye()) {
                ClientContext.renderer.onEyeRendered();
            }
            profiler.pop();
            timings.partEnded(DebugFramePart.of(renderPass));
            profiler.pop();
        }


        ShaderCompatHelper.bridge().endFrame();

        ((VRGameCamera) McGameRenderer.mainCamera(MC.gameRenderer)).restoreToHMD();
    }

    private void renderOverlaysAfterPostProcessing(RenderContext context) {
        McModelViewStack.push();
        McModelViewStack.identity();
        McModelViewStack.apply();

        McProjection.State projection = McProjection.save();
        try{
            ClientContext.decorationRenderer.renderAfterPostProcessing(new PoseStack(), context.partialTicks());
        } finally {
            McProjection.restore(projection);
            McModelViewStack.pop();
            McModelViewStack.apply();
        }

        GLUtils.checkGLError("post VROverlays skipping post processing");
    }

    @Override
    public void destroy() {

    }

    private void renderPass(VRRenderPass renderPass,
                            RenderContext context
    ) {
        VRRenderState.startVRWorldPhase(renderPass);

        if (McRenderTarget.mainTarget() == null) {
            LOGGER.warn("Visor: no render target for pass {}; requesting renderer reinit.", renderPass);
            VRRenderState.startVanillaPhase();
            ClientContext.renderer.prepareReinit("Missing target for pass " + renderPass);
            return;
        }

        McRenderTarget.bindWrite(McRenderTarget.mainTarget());
        McGlState.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
        McGlState.clear(16384);
        McGlState.enableDepthTest();

        ShaderCompatHelper.bridge().beginEye(renderPass.getEyeOrLeft());

        McGlState.clearShaderTexture(0);
        McGlState.clearShaderTexture(1);
        McGlState.clearShaderTexture(2);

        VRCameraEntitySwap.restoreIfLeaked();
        try {
            //? if >=26.1 {
            if (context.renderLevel() && MC.level != null && MC.player != null
                    && MC.isGameLoadFinished()) {
                VRCameraEntitySwap.cacheCameraEntity(MC.getCameraEntity());
                VRCameraEntitySwap.setupCameraEntityAsVRCamera();
                VRCameraOverlaps.updateCameraOverlaps();
            }
            //?}
            McGameRenderer.render(
                    MC.gameRenderer,
                    context.partialTicks(),
                    context.nanoTime(),
                    context.renderLevel()
            );
        } finally {
            VRCameraEntitySwap.restoreAll();
        }
        //render game is outside of VR control. many mods might interfere
        //so, we drain GL errors instead of crash
        RenderStateHelper.drainExternalGLErrors("VR level render");

        if (ShaderCompatHelper.isShaderActive()) {
            McRenderTarget.bindWrite(McRenderTarget.mainTarget());
            McModelViewStack.push();
            McModelViewStack.identity();
            McModelViewStack.apply();
            ClientContext.decorationRenderer.renderShaderUi(new PoseStack(), context.partialTicks());
            McModelViewStack.pop();
            McModelViewStack.apply();
        }

        if (renderPass.isEye()) {
            RenderTarget eyeTarget = renderPass == VRRenderPass.EYE_LEFT
                    ? ClientContext.renderer.getTextureLeftEye().getRenderTarget()
                    : ClientContext.renderer.getTextureRightEye().getRenderTarget();

            context.profiler().push("VR post processing");
            VRShaders.getPostProcess().finishEye(
                    renderPass == VRRenderPass.EYE_LEFT
                            ? EyeType.LEFT : EyeType.RIGHT,
                    McRenderTarget.mainTarget(),
                    eyeTarget,
                    ClientContext.renderer.mainTarget.getScalingTarget(),
                    context.partialTicks()
            );
            context.profiler().pop();
        }

        renderOverlaysAfterPostProcessing(context);

        ShaderCompatHelper.bridge().endEye();
    }



}
