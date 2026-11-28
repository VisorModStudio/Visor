package org.vmstudio.visor.core.client;

import com.mojang.blaze3d.platform.InputConstants;
import org.vmstudio.visor.api.client.input.InputHelper;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.vmstudio.visor.api.VisorClientState;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.ModLoader;
import org.vmstudio.visor.api.client.VRPlayMode;
import org.vmstudio.visor.api.client.VRStateMode;
import org.vmstudio.visor.api.client.events.SessionStateChangedVREvent;
import org.vmstudio.visor.api.client.render.RenderPhase;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.api.client.render.VRSceneType;

import org.vmstudio.visor.core.client.gui.screens.VRInactiveScreen;
import org.vmstudio.visor.core.client.gui.screens.VRPauseMenuScreen;
import org.vmstudio.visor.core.client.gui.screens.VRErrorReportScreen;
import org.vmstudio.visor.core.client.render.VRRenderState;
import org.vmstudio.visor.core.client.render.camera.VRCameraEntitySwap;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.common.utils.LoggerUtils;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.core.client.utils.ClientUtils;
import org.vmstudio.visor.api.compatibility.mcversion.McVersionClientUtils;
import org.vmstudio.visor.api.compatibility.mcversion.render.McGlState;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class VisorState implements VisorClientState {


    private static VRStateMode state = VRStateMode.OFF;


    public static int TICK_COUNT;

    public static long FRAME_COUNT;

    @Setter
    private static boolean minecraftLoaded = false;

    private static Runnable delayedErrorHandling = null;
    @Getter
    private static boolean vrInitFailed = false;

    @Getter @Setter
    private static EntityRendererProvider.Context delayedVrBodyInit = null;


    private static int sessionHiddenSinceTick = -1;


    public static VRStateMode get(){
        return state;
    }

    public static void updateState() {

        //STARTUP (intended to be called only once)
        if (ClientContext.visor == null) {
            if (!minecraftLoaded) {
                return;
            }
            startClient();
        }

        //HANDLE DELAYED ERROR IN WORLD
        if(MC != null){
            if(delayedErrorHandling != null
                    && (McVersionClientUtils.screen() instanceof DisconnectedScreen
                    || McVersionClientUtils.screen() instanceof TitleScreen)){
                delayedErrorHandling.run();
                delayedErrorHandling = null;
            }
            if(MC.level != null){
                //clean message
                vrInitFailed = false;
            }
        }

        //INIT & DESTROY
        boolean canInit = VRClientSettings.getVrPlayMode().canInitVR();
        if (canInit) {
            if (state.isNotInitialized()) {
                initVR();
                return;
            }
        } else if (state.isInitialized()) {
            destroyVR();
            return;
        }

        if (state.isNotInitialized()) {
            return;
        }

        //ACTIVE & FOCUSED
        ClientContext.visor.syncVRState();


        var playMode = VRClientSettings.getVrPlayMode();
        boolean changed = updateActive(playMode.canPlayVR());
        if(changed && !(playMode == VRPlayMode.WORLD_ONLY && state.isActive())){
            ClientUtils.disconnect("VR state changed");
            return;
        }

        if (state.isActive()) {
            if (ClientContext.visor.isFocused()) {
                setState(VRStateMode.FOCUSED);
            } else {
                if (state != VRStateMode.ACTIVE) {
                    if (MC.level != null) {
                        McVersionClientUtils.setScreen(new VRPauseMenuScreen());
                    }
                }
                setState(VRStateMode.ACTIVE);
            }
            updateInactiveScreen();
        } else {
            ClientContext.visor.idleVRFrame();
        }


    }

    private static void startClient() {
        checkVRModConflict();
        try {
            if (ClientContext.visor != null) {
                return;
            }

            VisorClientImpl.LOGGER.info("Starting Visor client...");

            VisorAPI.Instance.setClientState(new VisorState());

            ClientContext.visor = new VisorClientImpl();
            VisorAPI.Instance.setClient(
                    ClientContext.visor
            );
            ClientContext.visor.prepare();


            VisorClientImpl.LOGGER.info(
                    "Current VR Play Mode: {}",
                    VRClientSettings.getVrPlayMode()
            );
        } catch (Throwable e) {
            destroyVRWithErrorScreen(e);
        }

    }

    private static void checkVRModConflict() {
        if(!ModLoader.get().isModLoaded("vivecraft")){
            return;
        }
        throw new IllegalStateException(
                "Visor detected Vivecraft in the mod list."
                        + " Two VR mods cannot drive Minecraft at the same time,"
                        + " so remove either Visor or Vivecraft and launch again."
        );
    }

    private static void initVR() {
        try {
            VisorClientImpl.LOGGER.info("Initializing VR session...");

            if (!McGlState.isOpenGl()) {
                throw new IllegalStateException("Visor renders VR with OpenGL and the game runs on another graphics API:"
                        + " select OpenGL as the graphics API in the video settings and restart the game");
            }

            ClientContext.visor.initializeVR();
            VRRenderState.startVanillaPhase();

            setState(VRStateMode.INITIALIZED);
            vrInitFailed = false;

            VisorClientImpl.LOGGER.info("VR session INIT SUCCESS");
            LoggerUtils.sendPcInfo();
        } catch (Throwable e) {
            initFailed(e);
        }
    }

    //Has to be stable, on error MC will be crashed
    private static boolean updateActive(boolean active) {
        if (state.isActive() == active) {
            return false;
        }

        if (active) {
            activate();
        } else {
            deactivate();
        }


        if (!MC.getSoundManager()
                .getAvailableSounds().isEmpty()) {
            MC.getSoundManager().reload();
        }

        resizeDisplay();
        McVersionClientUtils.updateVsync(MC);
        ClientContext.renderer.prepareReinit("Switched state");
        return true;
    }

    private static void resizeDisplay() {
        try {
            McVersionClientUtils.resizeDisplay(MC);
        } catch (Throwable e) {
            Screen screen = McVersionClientUtils.screen();
            if (screen == null) {
                throw e;
            }
            VisorClientImpl.LOGGER.error("Closing {}, it failed to re-init on the VR state switch",
                    screen.getClass().getName(), e);
            McVersionClientUtils.setScreen(null);
            McVersionClientUtils.resizeDisplay(MC);
        }
    }

    private static void activate() {
        setState(VRStateMode.ACTIVE);
        sessionHiddenSinceTick = -1;

        if (MC.player != null) {
            ClientContext.localPlayer.recenterOrigin(
                    MC.player, false
            );
        }
        InputHelper.grabOrReleaseMouse(
                InputHelper.CURSOR_NORMAL,
                MC.mouseHandler.xpos(),
                MC.mouseHandler.ypos()
        );
    }

    private static void deactivate() {
        setState(VRStateMode.INITIALIZED);
        VRRenderState.startVanillaPhase();
        VRCameraEntitySwap.restoreAll();

        if (MC.gameRenderer != null) {
            MC.gameRenderer.checkEntityPostEffect(
                    MC.options.getCameraType().isFirstPerson()
                            ? MC.getCameraEntity() : null
            );
        }
        if (McVersionClientUtils.screen() != null || MC.level == null) {
            MC.mouseHandler.releaseMouse();
            InputHelper.grabOrReleaseMouse(
                    InputHelper.CURSOR_NORMAL,
                    MC.mouseHandler.xpos(),
                    MC.mouseHandler.ypos()
            );
        } else {
            MC.mouseHandler.grabMouse();
            InputHelper.grabOrReleaseMouse(
                    InputHelper.CURSOR_DISABLED,
                    MC.mouseHandler.xpos(),
                    MC.mouseHandler.ypos()
            );
        }
    }

    private static void updateInactiveScreen() {
        Screen screen = McVersionClientUtils.screen();
        if (ClientContext.visor.isSessionVisible()) {
            sessionHiddenSinceTick = -1;
            if (screen instanceof VRInactiveScreen inactiveScreen) {
                inactiveScreen.onClose();
            }
            return;
        }
        if (sessionHiddenSinceTick < 0) {
            sessionHiddenSinceTick = TICK_COUNT;
        }
        if (TICK_COUNT - sessionHiddenSinceTick < 40 //INACTIVE_SCREEN_DELAY_TICKS
                || screen instanceof VRInactiveScreen
                || McVersionClientUtils.isLevelTransitionScreen(screen)) {
            return;
        }
        McVersionClientUtils.setScreen(new VRInactiveScreen(screen));
    }

    public static void destroyVRWithErrorScreen(Throwable throwable) {
        LoggerUtils.printError(throwable);
        destroyVR();
        setVrPlayMode(VRPlayMode.DISABLED);

        if(MC.level != null) {
            //? if >=1.21.6 {
            MC.level.disconnect(net.minecraft.network.chat.Component.translatable("multiplayer.status.quitting"));
            //?} else {
            /*MC.level.disconnect();
            *///?}
        }
        delayedErrorHandling = ()-> VRErrorReportScreen.catchError(throwable,true);
    }

    private static void initFailed(Throwable throwable){
        destroyVR();

        setVrPlayMode(VRPlayMode.DISABLED);
        ClientContext.settingsManager.saveOptions();

        vrInitFailed = true;
        LoggerUtils.printError(throwable);
    }

    public static void destroyVR() {
        if (ClientContext.visor != null) {
            updateActive(false);
            setState(VRStateMode.OFF);
            ClientContext.visor.destroy();
        }else{
            setState(VRStateMode.OFF);
        }

    }
    public static void clearVrInitFailed() {
        vrInitFailed = false;
    }

    public static void setVrPlayMode(@NotNull VRPlayMode vrPlayMode) {
        if(vrPlayMode != VRPlayMode.DISABLED) {
            clearVrInitFailed();
        }
        VRClientSettings.setVrPlayMode(vrPlayMode);
        VisorClientImpl.LOGGER.info(
                "Changed VR Play Mode to: {}",
                VRClientSettings.getVrPlayMode()
        );
    }

    @Override
    public @NotNull VRStateMode stateMode() {
        return state;
    }

    @Override
    public @NotNull VRPlayMode playMode() {
        return VRClientSettings.getVrPlayMode();
    }

    @Override
    public @NotNull RenderPhase renderPhase() {
        return VRRenderState.getPhase();
    }

    @Override
    public VRRenderPass renderPass() {
        return VRRenderState.getRenderPass();
    }

    @Override
    public @NotNull VRSceneType sceneType() {
        return VRRenderState.getSceneType();
    }

    private static void setState(@NotNull VRStateMode newState) {
        if (state == newState) {
            return;
        }
        VRStateMode previousState = state;
        state = newState;
        VisorAPI.eventBus().callEvent(
                new SessionStateChangedVREvent(previousState, newState)
        );
    }
}
