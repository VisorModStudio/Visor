package org.vmstudio.visor.core.client.render;

import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import lombok.Getter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.events.render.RenderPhaseStartedVREvent;
import org.vmstudio.visor.api.client.player.body.VRBodyType;
import org.vmstudio.visor.api.client.render.VRSceneType;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderTarget;
import org.vmstudio.visor.compatibility.immportals.ImmPortalsCompatHelper;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.player.VRClientPlayers;
import org.vmstudio.visor.api.client.render.RenderPhase;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.extensions.client.WindowExtension;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.client.settings.enums.MirrorMode;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class VRRenderState {

    @Getter @NotNull
    private static RenderPhase phase = RenderPhase.VANILLA;

    @Getter
    private static VRRenderPass renderPass = VRRenderPass.NULL;



    @Getter
    private static MainTarget vanillaTarget = null;

    @Getter
    private static VRSceneType sceneType = VRSceneType.MAIN_MENU;

    public static void updateSceneType(){
        sceneType = isInMainMenu() ? VRSceneType.MAIN_MENU : VRSceneType.WORLD;
    }

    public static void initVanillaTarget(MainTarget target){
        if(vanillaTarget != null){
            throw new RuntimeException("Vanilla target already has been initialized!");
        }
        vanillaTarget = target;
    }


    public static void startVanillaPhase() {
        RenderPhase previous = phase;
        phase = RenderPhase.VANILLA;
        renderPass = VRRenderPass.NULL;
        McRenderTarget.setMainTarget(vanillaTarget);
        if (previous != phase) {
            VisorAPI.eventBus().callEvent(
                    new RenderPhaseStartedVREvent(
                            previous, phase, renderPass
                    )
            );
        }
    }

    public static void startVRGuiPhase() {
        RenderPhase previous = phase;
        phase = RenderPhase.VR_GUI;
        renderPass = VRRenderPass.GUI;
        McRenderTarget.setMainTarget(getTargetForPass(VRRenderPass.GUI));
        if (previous != phase) {
            VisorAPI.eventBus().callEvent(
                    new RenderPhaseStartedVREvent(
                            previous, phase, renderPass
                    )
            );
        }
    }

    public static void startVRWorldPhase(@NotNull VRRenderPass renderPass) {
        if(!renderPass.isWorld()){
            throw new RuntimeException(
                    "Tried to start VR_WORLD phase " +
                            "for render pass that is not rendering world: "+renderPass
            );
        }
        RenderPhase previous = phase;
        phase = RenderPhase.VR_WORLD;
        VRRenderState.renderPass = renderPass;
        McRenderTarget.setMainTarget(getTargetForPass(renderPass));
        if (previous != phase) {
            VisorAPI.eventBus().callEvent(
                    new RenderPhaseStartedVREvent(
                            previous, phase, renderPass
                    )
            );
        }
    }

    public static void startVRMirrorPhase(){
        RenderPhase previous = phase;
        phase = RenderPhase.VR_MIRROR;
        renderPass = VRRenderPass.NULL;
        //? if >=1.21.5 {
        RenderTarget mirror = ClientContext.renderer.mainTarget.getMirrorTarget();
        if (vanillaTarget.width != mirror.width || vanillaTarget.height != mirror.height) {
            McRenderTarget.resize(vanillaTarget, mirror.width, mirror.height);
        }
        McRenderTarget.setMainTarget(vanillaTarget);
        //?} else {
        /*McRenderTarget.setMainTarget(ClientContext.renderer.mainTarget.getMirrorTarget());
        *///?}
        if (previous != phase) {
            VisorAPI.eventBus().callEvent(new RenderPhaseStartedVREvent(previous, phase, renderPass));
        }
    }

    public static RenderTarget getTargetForPass(VRRenderPass renderPass){
        if(VisorState.get().isNotInitialized()
                || renderPass == null){
            return vanillaTarget;
        }
        return switch (renderPass){
            case NULL -> vanillaTarget;
            case GUI ->
                    ClientContext.renderer.guiTarget.getTarget();
            case EYE_LEFT, EYE_RIGHT ->
                    ClientContext.renderer.mainTarget.getTarget();
            case CENTER ->
                    ClientContext.renderer.firstPersonTarget.getTarget();
            case THIRD_PERSON ->
                    ClientContext.renderer.thirdPersonTarget.getTarget();
        };
    }

    public static boolean isSelfModelRender(Entity entity) {
        return canRenderSelfModel(entity) && isSelfModelAllowed();
    }
    public static boolean isSelfModelHandsRender(Entity entity) {
        return canRenderSelfModel(entity) && isSelfModelHandsAllowed();
    }

    public static boolean isSelfModelRenderCamera() {
        if(!canRenderSelfModel(MC.getCameraEntity())){
            return false;
        }
        return isSelfModelAllowed()
                || renderPass.isThirdPerson();
    }
    public static boolean isSelfModelPlayer(Entity entity) {
        if(VisorState.get().isNotActive()){
            return false;
        }
        if(entity == null){
            return false;
        }
        return entity == MC.player
                && entity == MC.getCameraEntity();
    }

    public static boolean isSpectatedVRView(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (VisorState.get().isActive()) {
            return false;
        }
        if (ClientContext.visor == null
                || ClientContext.localPlayer == null) {
            return false;
        }
        if (MC == null || MC.options == null) {
            return false;
        }
        if (entity != MC.getCameraEntity()
                || !MC.options.getCameraType().isFirstPerson()) {
            return false;
        }
        return VRClientPlayers.isTracked(entity);
    }

    public static boolean isViewFromEyesOf(Entity entity) {
        return isSelfModelRender(entity) || isSpectatedVRView(entity);
    }

    private static boolean canRenderSelfModel(Entity entity) {
        if(VisorState.get().isNotActive()){
            return false;
        }
        if(entity != MC.player
                || entity != MC.getCameraEntity()){
            return false;
        }
        if(entity == null){
            return false;
        }
        return !((LivingEntity) entity).isSleeping();
    }

    private static boolean isSelfModelAllowed() {
        if (ImmPortalsCompatHelper.isRenderingPortalWorld()) return false;
        return ClientContext.localPlayer.getBodyType().getSelfModelVisibility().isVisible()
                && renderPass.isFirstPerson();
    }
    private static boolean isSelfModelHandsAllowed() {
        return ClientContext.localPlayer.getBodyType().getSelfModelVisibility() == VRBodyType.ModelSelfVisibility.FULL
                && renderPass.isFirstPerson();
    }

    public static boolean isInMainMenu(){
        if(MC == null){
            return false;
        }
        return MC.level == null
                || MC.gameRenderer == null
                || McMinecraftClient.isLevelTransitionScreen(McMinecraftClient.screen())
                || McMinecraftClient.overlay() != null;
    }


    public static List<VRRenderPass> getActivePasses() {


        List<VRRenderPass> list = new ArrayList<>();
        list.add(VRRenderPass.EYE_LEFT);
        list.add(VRRenderPass.EYE_RIGHT);

        var windowModif =  ((WindowExtension) (Object)
                Minecraft.getInstance().getWindow());

        if (windowModif.visor$mcScreenWidth() > 0
                && windowModif.visor$mcScreenHeight() > 0) {
            MirrorMode mirrorMode = VRClientSettings.getMirrorMode();
            if (mirrorMode == MirrorMode.FIRST_PERSON) {
                list.add(VRRenderPass.CENTER);
            } else if (mirrorMode == MirrorMode.THIRD_PERSON) {
                list.add(VRRenderPass.THIRD_PERSON);
            } else if (mirrorMode == MirrorMode.MIXED_REALITY) {
                if (VRClientSettings.isMixedRealityWithFirstPerson() && VRClientSettings.isMixedRealityAsGrid2x2()) {
                    list.add(VRRenderPass.CENTER);
                }

                list.add(VRRenderPass.THIRD_PERSON);
            }
        }

        return list;
    }
}