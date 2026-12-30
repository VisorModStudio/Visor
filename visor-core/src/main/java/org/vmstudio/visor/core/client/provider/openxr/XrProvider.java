package org.vmstudio.visor.core.client.provider.openxr;

import lombok.Getter;
import me.phoenixra.atumvr.api.AtumVRLogger;
import me.phoenixra.atumvr.api.rendering.AtumVRRenderer;
import me.phoenixra.atumvr.core.XRProvider;
import me.phoenixra.atumvr.core.XRState;
import me.phoenixra.atumvr.core.enums.XRGraphicsApi;
import me.phoenixra.atumvr.core.enums.XRSessionState;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorClientImpl;
import org.vmstudio.visor.core.client.provider.openxr.render.XrRenderer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;
import org.lwjgl.openxr.FBDisplayRefreshRate;
import org.lwjgl.openxr.XR10;
import org.lwjgl.openxr.XrExtent2Df;
import org.lwjgl.openxr.XrSystemProperties;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class XrProvider extends XRProvider {

    @Getter
    private XRSessionState sessionState = XRSessionState.UNKNOWN;

    public XrProvider(@NotNull String appName, @NotNull AtumVRLogger logger) {
        super(appName, logger);

        ClientContext.rawPoseHandler = new XrRawPoseHandler(this);
        ClientContext.inputProvider = inputHandler;
    }

    @Override
    public void initializeVR() throws Throwable {

        super.initializeVR();

        ClientContext.rawPoseHandler.getTrackersData().setTracking(
                !getInputHandler().getTrackerProviders().isEmpty()
        );
        ClientContext.rawPoseHandler.getHandsData().setTracking(
                getInputHandler().getHandsProvider() != null
        );

        ClientContext.settingsManager.loadOptions();

        VisorClientImpl.LOGGER.info("OpenXR initialized");
    }

    @Override
    public void startFrame() {
        super.startFrame();
        ClientContext.rawPoseHandler.updatePose();
    }

    @Override
    public @Nullable XRGraphicsApi getGraphicsApiPreference() {
        return VRClientSettings.getGraphicsApi().toPreference();
    }

    @Override
    public @NotNull XRState createStateHandler() {
        return new XRState(this);
    }

    @Override
    public @NotNull XrInputHandler createInputHandler() {
        return new XrInputHandler(this);
    }

    @Override
    public @NotNull AtumVRRenderer createRenderer() {
        return new XrRenderer(this);
    }

    @Override
    public void onStateChanged(XRSessionState state) {
        sessionState = state;
    }

    @Override
    public @NotNull XrInputHandler getInputHandler() {
        return (XrInputHandler) super.getInputHandler();
    }

    public @NotNull String describeRuntime() {
        if (session == null || session.getInstance().getRuntimeName() == null) {
            return "none";
        }
        return session.getInstance().getRuntimeName() + " " + session.getInstance().getRuntimeVersionString();
    }

    public @NotNull String queryHeadsetName() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            XrSystemProperties properties = XrSystemProperties.calloc(stack)
                    .type(XR10.XR_TYPE_SYSTEM_PROPERTIES);
            int result = XR10.xrGetSystemProperties(
                    session.getInstance().getHandle(), session.getSystem().getSystemId(), properties
            );
            return result == XR10.XR_SUCCESS ? properties.systemNameString() : "unknown";
        }
    }

    /**
     * Frames the headset shows per second, 0 if unknown
     */
    public float queryRefreshRate() {
        if (session.getHandle().getCapabilities().XR_FB_display_refresh_rate) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                FloatBuffer refreshRate = stack.callocFloat(1);
                int result = FBDisplayRefreshRate.xrGetDisplayRefreshRateFB(session.getHandle(), refreshRate);
                if (result == XR10.XR_SUCCESS && refreshRate.get(0) > 0) {
                    return refreshRate.get(0);
                }
            }
        }
        // some runtimes double this period while the headset fills in frames
        long period = ClientContext.renderer.getFrameTimings().getDisplayPeriod();
        return period > 0 ? 1.0e9f / period : 0;
    }

    /**
     * Width and depth of the room boundary, null if the headset has none
     */
    public @Nullable Vector2f queryPlayArea() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            XrExtent2Df bounds = XrExtent2Df.calloc(stack);
            int result = XR10.xrGetReferenceSpaceBoundsRect(
                    session.getHandle(), XR10.XR_REFERENCE_SPACE_TYPE_STAGE, bounds
            );
            return result == XR10.XR_SUCCESS ? new Vector2f(bounds.width(), bounds.height()) : null;
        }
    }
}
