package org.vmstudio.visor.core.client.provider.openxr.render;

import lombok.Getter;
import me.phoenixra.atumvr.api.enums.EyeType;
import me.phoenixra.atumvr.api.input.device.AtumVRDeviceHMD;

import me.phoenixra.atumvr.api.rendering.AtumVRRenderContext;
import me.phoenixra.atumvr.api.utils.GLUtils;
import me.phoenixra.atumvr.core.enums.XRGraphicsApi;
import me.phoenixra.atumvr.core.session.opengl.XRGLFrameGuard;
import me.phoenixra.atumvr.core.session.vulkan.XRVulkanBridge;
import me.phoenixra.atumvr.core.input.device.XRDeviceHMD;
import org.vmstudio.visor.api.client.render.RenderPipelineStage;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.core.client.provider.VisorScene;
import org.vmstudio.visor.core.client.provider.openxr.XrProvider;
import org.vmstudio.visor.core.client.debug.timings.DebugFramePart;
import org.vmstudio.visor.core.client.debug.timings.DebugFrameTimings;
import org.vmstudio.visor.core.client.render.VRRendererBase;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.lwjgl.PointerBuffer;
import org.lwjgl.openxr.*;
import org.lwjgl.system.MemoryStack;

import java.nio.IntBuffer;
import java.util.EnumMap;
import java.util.Map;

//? if >=26.3 {
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLVideo;
//?} else {
//?}

public class XrRenderer extends VRRendererBase {
    @Getter
    private final XrProvider vrProvider;

    protected final int[] swapIndices = new int[2];

    protected XrEyeTexture[] leftFramebuffers;
    protected XrEyeTexture[] rightFramebuffers;

    protected XrCompositionLayerProjectionView.Buffer projectionLayerViews;

    protected XrPosef.Buffer bridgePrevPoses;
    protected XrFovf.Buffer bridgePrevFovs;

    boolean frameStarted;

    @Getter
    private final VisorScene currentScene;


    protected boolean frameShouldRender;

    private XRGLFrameGuard frameGuard;

    private final Map<EyeType, float[]> hiddenAreaTangents = new EnumMap<>(EyeType.class);
    private final Map<EyeType, float[]> hiddenAreaFrustum = new EnumMap<>(EyeType.class);

    public XrRenderer(XrProvider provider) {
        vrProvider = provider;
        currentScene = new VisorScene(this);
    }

    //? if >=26.3 {
    private long glWindow;
    private long glContext;
    private boolean glContextRestoreFailed;
    //?}

    @Override
    public void init() throws Throwable {
        frameGuard = vrProvider.getSession().getGlFrameGuard();
        //? if >=26.3 {
        glWindow = SDLVideo.SDL_GL_GetCurrentWindow();
        glContext = SDLVideo.SDL_GL_GetCurrentContext();
        //?}

        super.init();
    }

    @Override
    public void prepareFrame() {
        if(frameStarted) return;

        DebugFrameTimings timings = getFrameTimings();
        timings.partEnded(DebugFramePart.REST);
        //? if >=26.2 {
        McMinecraftClient.profiler().push("wait for GPU");
        frameGuard.awaitPreviousFrame();
        McMinecraftClient.profiler().pop();
        //?}

        try (MemoryStack stack = MemoryStack.stackPush()) {
            XrFrameState frameState = XrFrameState.calloc(stack).type(XR10.XR_TYPE_FRAME_STATE);

            frameGuard.beforeCall("xrWaitFrame");
            timings.waitStarted();
            McMinecraftClient.profiler().push("wait for headset");
            vrProvider.checkXRError(
                    XR10.xrWaitFrame(
                            vrProvider.getSession().getHandle(),
                            XrFrameWaitInfo.calloc(stack)
                                    .type(XR10.XR_TYPE_FRAME_WAIT_INFO),
                            frameState
                    ),
                    "xrWaitFrame", ""
            );
            McMinecraftClient.profiler().popPush("begin headset frame");

            vrProvider.setXrDisplayTime(frameState.predictedDisplayTime());
            timings.waitEnded(frameState.predictedDisplayTime(), frameState.predictedDisplayPeriod());

            frameGuard.beforeCall("xrBeginFrame");
            vrProvider.checkXRError(
                    XR10.xrBeginFrame(
                            vrProvider.getSession().getHandle(),
                            XrFrameBeginInfo.calloc(stack)
                                    .type(XR10.XR_TYPE_FRAME_BEGIN_INFO)
                    ),
                    "xrBeginFrame", ""
            );


            frameShouldRender = frameState.shouldRender();

            if (frameShouldRender) {
                XrViewState viewState = XrViewState.calloc(stack).type(XR10.XR_TYPE_VIEW_STATE);
                IntBuffer intBuf = stack.callocInt(1);

                XrViewLocateInfo viewLocateInfo = XrViewLocateInfo.calloc(stack);
                viewLocateInfo.set(
                        XR10.XR_TYPE_VIEW_LOCATE_INFO,
                        0,
                        XR10.XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO,
                        frameState.predictedDisplayTime(),
                        vrProvider.getSession().getXrAppSpace()
                );

                vrProvider.checkXRError(
                        XR10.xrLocateViews(
                                vrProvider.getSession().getHandle(),
                                viewLocateInfo, viewState,
                                intBuf, vrProvider.getSession().getSwapChain().getXrViewBuffer()
                        ),
                        "xrLocateViews", ""
                );

                long requiredView = XR10.XR_VIEW_STATE_ORIENTATION_VALID_BIT
                        | XR10.XR_VIEW_STATE_POSITION_VALID_BIT;
                if ((viewState.viewStateFlags() & requiredView) != requiredView) {
                    frameShouldRender = false;
                }
            }

            if (frameGuard.isSteamVRLinux()) {
                restoreGLContext();
                GLUtils.drainGLErrors();
            }
        }
        McMinecraftClient.profiler().pop();
        frameStarted = true;
    }

    @Override
    public void renderFrame(@NotNull AtumVRRenderContext context) {
        if (!shouldRenderFrame()) return;

        McMinecraftClient.profiler().push("wait for headset images");
        prepareSwapChains();

        if (isVulkanBridge()) {
            vrProvider.getSession().getVulkanBridge().beginFrameGL();
        }
        McMinecraftClient.profiler().pop();
        getFrameTimings().partEnded(DebugFramePart.HANDOVER);
        getCurrentScene().render(context);
    }

    @Override
    protected boolean shouldRenderFrame() {
        return frameStarted && frameShouldRender;
    }

    @Override
    protected void endFrame() {
        if (!frameStarted) return;
        frameStarted = false;
        finishFrame();
    }

    @Override
    public void onEyeRendered() {
        frameGuard.afterEyeRendered();
    }

    @Override
    public void onStageRendered(RenderPipelineStage stage) {
        //? if >=26.2 {
        if (stage == RenderPipelineStage.AFTER_TRANSLUCENT) {
            McMinecraftClient.profiler().push("submit to GPU");
            frameGuard.fenceFrame();
            McMinecraftClient.profiler().pop();
        }
        //?}
    }

    private void prepareSwapChains(){
        this.projectionLayerViews = XrCompositionLayerProjectionView.calloc(2);
        try (MemoryStack stack = MemoryStack.stackPush()) {

            IntBuffer intBuf2 = stack.callocInt(1);

            boolean bridge = isVulkanBridge();
            boolean delayedContent = bridge && vrProvider.getSession()
                    .getVulkanBridge().isContentOneFrameDelayed();
            if (bridge && bridgePrevPoses == null) {
                bridgePrevPoses = XrPosef.calloc(2);
                bridgePrevFovs = XrFovf.calloc(2);
            }

            for (EyeType eyeType : EyeType.values()) {
                int index = eyeType.getIndex();
                XrSwapchain xrSwapchain = vrProvider.getSession()
                        .getSwapChain().getHandle(index);

                frameGuard.beforeCall("xrAcquireSwapchainImage");
                vrProvider.checkXRError(
                        XR10.xrAcquireSwapchainImage(
                                xrSwapchain,
                                XrSwapchainImageAcquireInfo
                                        .calloc(stack)
                                        .type(XR10.XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO),
                                intBuf2
                        ),
                        "xrAcquireSwapchainImage", eyeType.name()
                );

                frameGuard.beforeCall("xrWaitSwapchainImage");
                vrProvider.checkXRError(
                        XR10.xrWaitSwapchainImage(xrSwapchain,
                                XrSwapchainImageWaitInfo.calloc(stack)
                                        .type(XR10.XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO)
                                        .timeout(XR10.XR_INFINITE_DURATION)
                        ),
                        "xrWaitSwapchainImage", eyeType.name()
                );

                this.swapIndices[index] = intBuf2.get(0);

                XrView xrView = vrProvider.getInputHandler()
                        .getDevice(AtumVRDeviceHMD.ID, XRDeviceHMD.class)
                        .getXrView(eyeType);
                var projectionView = this.projectionLayerViews.get(index)
                        .type(XR10.XR_TYPE_COMPOSITION_LAYER_PROJECTION_VIEW);
                if (delayedContent) {
                    projectionView.pose(bridgePrevPoses.get(index))
                            .fov(bridgePrevFovs.get(index));
                } else {
                    projectionView.pose(xrView.pose())
                            .fov(xrView.fov());
                }
                if (bridge) {
                    bridgePrevPoses.get(index).set(xrView.pose());
                    bridgePrevFovs.get(index).set(xrView.fov());
                }
                XrSwapchainSubImage subImage = projectionView.subImage();
                subImage.swapchain(xrSwapchain);
                subImage.imageRect().offset().set(0, 0);
                subImage.imageRect().extent().set(resolutionWidth, resolutionHeight);
                subImage.imageArrayIndex(0);
            }

        }
    }

    public void finishFrame(){
        try (MemoryStack stack = MemoryStack.stackPush()) {
            XrFrameEndInfo frameEndInfo = XrFrameEndInfo.calloc(stack)
                    .type(XR10.XR_TYPE_FRAME_END_INFO)
                    .displayTime(vrProvider.getXrDisplayTime())
                    .environmentBlendMode(XR10.XR_ENVIRONMENT_BLEND_MODE_OPAQUE);

            if (frameShouldRender) {
                if (isVulkanBridge()) {
                    //must be submitted before the images are released
                    vrProvider.getSession().getVulkanBridge().transferFrame(
                            swapIndices[EyeType.LEFT.getIndex()],
                            swapIndices[EyeType.RIGHT.getIndex()]
                    );
                }
                frameGuard.beforeRelease();
                for (EyeType eyeType : EyeType.values()) {
                    frameGuard.beforeCall("xrReleaseSwapchainImage");
                    vrProvider.checkXRError(
                            XR10.xrReleaseSwapchainImage(
                                    vrProvider.getSession().getSwapChain()
                                            .getHandle(eyeType.getIndex()),
                                    XrSwapchainImageReleaseInfo.calloc(stack)
                                            .type(XR10.XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO)),
                            "xrReleaseSwapchainImage", eyeType.name()
                    );
                }

                XrCompositionLayerProjection compositionLayerProjection = XrCompositionLayerProjection.calloc(stack)
                        .type(XR10.XR_TYPE_COMPOSITION_LAYER_PROJECTION)
                        .space(vrProvider.getSession().getXrAppSpace())
                        .views(this.projectionLayerViews);

                PointerBuffer layers = stack.callocPointer(1);
                layers.put(compositionLayerProjection);
                layers.flip();

                frameEndInfo.layers(layers);
            }

            frameGuard.beforeCall("xrEndFrame");
            vrProvider.checkXRError(
                    XR10.xrEndFrame(vrProvider.getSession().getHandle(), frameEndInfo),
                    "xrEndFrame", ""
            );

            if (frameShouldRender) {
                this.projectionLayerViews.close();
            }
        }

        if (frameGuard.isSteamVRLinux()) {
            restoreGLContext();
            GLUtils.drainGLErrors();
        }
    }



    @Override
    public Matrix4f getProjectionMatrix(EyeType eyeType, float nearClip, float farClip) {
        XrFovf fov = vrProvider.getInputHandler()
                .getDevice(AtumVRDeviceHMD.ID, XRDeviceHMD.class)
                .getXrView(eyeType).fov();

        return new Matrix4f()
                .setPerspectiveOffCenterFov(
                        fov.angleLeft(),
                        fov.angleRight(),
                        fov.angleDown(),
                        fov.angleUp(),
                        nearClip,
                        farClip
                );
    }


    @Override
    public float[] getHiddenAreaVertices(EyeType eyeType) {
        float[] tangents = hiddenAreaTangents.get(eyeType);
        if (tangents != null) {
            projectHiddenArea(eyeType, tangents);
        }
        return super.getHiddenAreaVertices(eyeType);
    }

    private void projectHiddenArea(EyeType eyeType, float[] tangents) {
        XrFovf fov = vrProvider.getInputHandler()
                .getDevice(AtumVRDeviceHMD.ID, XRDeviceHMD.class)
                .getXrView(eyeType).fov();

        float left = (float) Math.tan(fov.angleLeft());
        float right = (float) Math.tan(fov.angleRight());
        float down = (float) Math.tan(fov.angleDown());
        float up = (float) Math.tan(fov.angleUp());

        float width = right - left;
        float height = up - down;
        if (width <= 0.0F || height <= 0.0F) {
            // xrLocateViews has not filled the view yet
            return;
        }

        float[] frustum = hiddenAreaFrustum.get(eyeType);
        if (frustum != null
                && frustum[0] == left && frustum[1] == right
                && frustum[2] == down && frustum[3] == up) {
            return;
        }
        hiddenAreaFrustum.put(eyeType, new float[]{left, right, down, up});

        float[] pixels = hiddenArea.get(eyeType);
        float pixelsPerUnitX = getResolutionWidth() / width;
        float pixelsPerUnitY = getResolutionHeight() / height;
        for (int i = 0; i < tangents.length; i += 2) {
            pixels[i] = (tangents[i] - left) * pixelsPerUnitX;
            pixels[i + 1] = (tangents[i + 1] - down) * pixelsPerUnitY;
        }
    }

    @Override
    protected void setupResolution(MemoryStack stack) {
        resolutionWidth = vrProvider.getSession().getSwapChain().getEyeWidth();
        resolutionHeight = vrProvider.getSession().getSwapChain().getEyeHeight();
    }


    @Override
    protected void setupEyes() {
        if (isVulkanBridge()) {
            setupEyesVulkanBridge();
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (EyeType eyeType : EyeType.values()) {
                int eyeIndex = eyeType.getIndex();
                XrSwapchain xrSwapchain = vrProvider.getSession()
                        .getSwapChain().getHandle(eyeIndex);

                IntBuffer intBuffer = stack.ints(0); //Set value to 0
                int error = XR10.xrEnumerateSwapchainImages(xrSwapchain, intBuffer, null);
                vrProvider.checkXRError(error, "xrEnumerateSwapchainImages", "get count");

                int imageCount = intBuffer.get(0);
                XrSwapchainImageOpenGLKHR.Buffer swapchainImageBuffer = vrProvider
                        .getSession().getSwapChain().createImageBuffers(imageCount,
                                stack);

                error = XR10.xrEnumerateSwapchainImages(xrSwapchain, intBuffer,
                        XrSwapchainImageBaseHeader.create(swapchainImageBuffer.address(), swapchainImageBuffer.capacity()));
                vrProvider.checkXRError(error, "xrEnumerateSwapchainImages", "get images");

                XrEyeTexture[] framebuffers = new XrEyeTexture[imageCount];
                for (int i = 0; i < imageCount; i++) {
                    XrSwapchainImageOpenGLKHR openxrImage = swapchainImageBuffer.get(i);
                    framebuffers[i] = new XrEyeTexture(
                            resolutionWidth, resolutionHeight,
                            openxrImage.image(),
                            eyeIndex
                    ).init();
                    GLUtils.checkGLError(eyeType.name() + " " + i + " framebuffer setup");
                }
                if (eyeType == EyeType.LEFT) {
                    this.leftFramebuffers = framebuffers;
                } else {
                    this.rightFramebuffers = framebuffers;
                }
            }
        }

    }

    protected void setupEyesVulkanBridge() {
        XRVulkanBridge bridge = vrProvider.getSession().getVulkanBridge();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (EyeType eyeType : EyeType.values()) {
                int eyeIndex = eyeType.getIndex();
                XrSwapchain xrSwapchain = vrProvider.getSession()
                        .getSwapChain().getHandle(eyeIndex);

                IntBuffer intBuffer = stack.ints(0);
                int error = XR10.xrEnumerateSwapchainImages(xrSwapchain, intBuffer, null);
                vrProvider.checkXRError(error, "xrEnumerateSwapchainImages", "get count");

                int imageCount = intBuffer.get(0);
                XrSwapchainImageVulkanKHR.Buffer swapchainImageBuffer =
                        bridge.createImageBuffers(imageCount, stack);
                error = XR10.xrEnumerateSwapchainImages(xrSwapchain, intBuffer,
                        XrSwapchainImageBaseHeader.create(swapchainImageBuffer.address(), swapchainImageBuffer.capacity()));
                vrProvider.checkXRError(error, "xrEnumerateSwapchainImages", "get images");

                int textureId = bridge.setupEye(
                        eyeIndex, swapchainImageBuffer,
                        resolutionWidth, resolutionHeight
                );
                XrEyeTexture texture = new XrEyeTexture(
                        resolutionWidth, resolutionHeight,
                        textureId,
                        eyeIndex
                ).init();
                GLUtils.checkGLError(eyeType.name() + " bridge framebuffer setup");

                if (eyeType == EyeType.LEFT) {
                    this.leftFramebuffers = new XrEyeTexture[]{texture};
                } else {
                    this.rightFramebuffers = new XrEyeTexture[]{texture};
                }
            }
        }
    }

    private boolean isVulkanBridge() {
        return vrProvider.getSession().getGraphicsApi() == XRGraphicsApi.VULKAN;
    }

    @Override
    protected void setupHiddenArea(MemoryStack stack) {
        if (!getVrProvider().getSession().getInstance()
                .getHandle().getCapabilities().XR_KHR_visibility_mask) {
            getVrProvider().getLogger().logInfo(
                    "XR_KHR_visibility_mask not supported by runtime, skipping hidden-area mesh"
            );
            return;
        }
        hiddenAreaTangents.clear();
        hiddenAreaFrustum.clear();
        try {
            loadHiddenAreaMesh(stack);
        } catch (Throwable e) {
            hiddenArea.clear();
            hiddenAreaTangents.clear();
            hiddenAreaFrustum.clear();
            getVrProvider().getLogger().logError(
                    "Failed to load hidden-area mesh, continuing without it: "
                            + e.getClass().getSimpleName() + ": " + e.getMessage()
            );
        }
    }

    private void loadHiddenAreaMesh(MemoryStack stack) {
        XrSession xrSession = getVrProvider().getSession().getHandle();
        for (int eye = 0; eye < 2; ++eye) {
            // 1) Allocate the mask struct
            XrVisibilityMaskKHR mask = XrVisibilityMaskKHR
                    .calloc(stack)
                    .type(KHRVisibilityMask.XR_TYPE_VISIBILITY_MASK_KHR)
                    .next(0);

            // 2) First call: get counts
            getVrProvider().checkXRError(
                    KHRVisibilityMask.xrGetVisibilityMaskKHR(
                            xrSession,
                            XR10.XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO,
                            eye,
                            KHRVisibilityMask.XR_VISIBILITY_MASK_TYPE_HIDDEN_TRIANGLE_MESH_KHR,
                            mask
                    ),
                    "xrGetVisibilityMaskKHR",
                    "query counts"
            );
            int vertCount  = mask.vertexCountOutput();
            int indexCount = mask.indexCountOutput();

            if (indexCount <= 0) {
                getVrProvider().getLogger().logInfo("No hidden-area mesh found for eye " + eye);
                continue;
            }

            // 3) Allocate buffers for the data
            XrVector2f.Buffer verts  = XrVector2f.calloc(vertCount, stack);
            IntBuffer idxBuf = stack.mallocInt(indexCount);

            mask
                    .vertexCapacityInput(vertCount)
                    .indexCapacityInput(indexCount)
                    .vertices(verts)
                    .indices(idxBuf);

            // 4) Second call: actually fill verts & indices
            getVrProvider().checkXRError(
                    KHRVisibilityMask.xrGetVisibilityMaskKHR(
                            xrSession,
                            XR10.XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO,
                            eye,
                            KHRVisibilityMask.XR_VISIBILITY_MASK_TYPE_HIDDEN_TRIANGLE_MESH_KHR,
                            mask
                    ),
                    "xrGetVisibilityMaskKHR",
                    "retrieve mesh"
            );

            // 5) Flatten into a tri-list (x,y,x,y,…).
            float[] tangents = new float[indexCount * 2];
            for (int i = 0; i < indexCount; i++) {
                XrVector2f v = verts.get(idxBuf.get(i));
                tangents[i * 2] = v.x();
                tangents[i * 2 + 1] = v.y();
            }

            hiddenAreaTangents.put(EyeType.fromIndex(eye), tangents);
            hiddenArea.put(EyeType.fromIndex(eye), new float[tangents.length]);
            getVrProvider().getLogger().logInfo(
                    "Hidden-area mesh loaded for eye " + eye + " (" + (indexCount / 3) + " triangles)"
            );
        }
    }


    @Override
    public XrEyeTexture getTextureLeftEye() {
        if(leftFramebuffers==null){
            return null;
        }
        //the bridge has a single intermediate target per eye
        return leftFramebuffers[isVulkanBridge() ? 0 : swapIndices[EyeType.LEFT.getIndex()]];
    }

    @Override
    public XrEyeTexture getTextureRightEye() {
        if(rightFramebuffers==null){
            return null;
        }
        return rightFramebuffers[isVulkanBridge() ? 0 : swapIndices[EyeType.RIGHT.getIndex()]];
    }

    protected void restoreGLContext() {
        if (frameGuard.isSteamVRLinux()) {
            //? if >=26.3 {
            SDLVideo.SDL_GL_MakeCurrent(glWindow, 0L);
            boolean restored = SDLVideo.SDL_GL_MakeCurrent(glWindow, glContext);
            if (!restored && !glContextRestoreFailed) {
                getVrProvider().getLogger().logError("Failed to restore the GL context: " + SDLError.SDL_GetError());
            }
            glContextRestoreFailed = !restored;
            //?} else {
            /*org.lwjgl.glfw.GLFW.glfwMakeContextCurrent(getWindowHandle());
            *///?}
        }
    }
}
