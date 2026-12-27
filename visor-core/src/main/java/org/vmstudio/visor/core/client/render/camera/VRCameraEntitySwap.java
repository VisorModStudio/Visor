package org.vmstudio.visor.core.client.render.camera;

import lombok.Getter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.api.common.player.VRPose;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorClientImpl;
import org.vmstudio.visor.core.client.render.VRRenderState;

// camera entity moved to a VR pose
public class VRCameraEntitySwap {

    @Getter
    private static VRCameraEntityCache cameraEntityCache = new VRCameraEntityCache();

    private static Entity swappedEntity;
    private static int swapDepth;


    public static void cacheCameraEntity(Entity cameraEntity) {
        if (cameraEntity != null) {
            swapDepth++;
            if (swappedEntity == null) {
                LivingEntity livingEntity = cameraEntity instanceof LivingEntity ent ? ent : null;
                cameraEntityCache = new VRCameraEntityCache(
                        cameraEntity.getX(), cameraEntity.getY(),
                        cameraEntity.getZ(),

                        cameraEntity.xOld, cameraEntity.yOld,
                        cameraEntity.zOld,

                        cameraEntity.xo, cameraEntity.yo,
                        cameraEntity.zo,

                        livingEntity != null ? livingEntity.yHeadRot : cameraEntity.getYRot(),
                        cameraEntity.getXRot(),

                        livingEntity != null ? livingEntity.yHeadRotO : cameraEntity.yRotO,
                        cameraEntity.xRotO,

                        cameraEntity.getEyeHeight()
                );
                swappedEntity = cameraEntity;
            }
        }
    }

    public static void setupCameraEntity(VRPose vrPose) {
        Entity cameraEntity = swappedEntity;
        if (cameraEntity == null) {
            return;
        }
        var position = vrPose.getPosition();
        float x = position.x();
        float y = position.y();
        float z = position.z();

        cameraEntity.setPosRaw(x, y, z);
        cameraEntity.xo = cameraEntity.xOld = x;
        cameraEntity.yo = cameraEntity.yOld = y;
        cameraEntity.zo = cameraEntity.zOld = z;

        cameraEntity.setXRot(-vrPose.getPitchDegrees());
        cameraEntity.setYRot(vrPose.getYawDegrees());
        cameraEntity.xRotO = cameraEntity.getXRot();
        if (cameraEntity instanceof LivingEntity livingEntity) {
            livingEntity.yHeadRot = cameraEntity.getYRot();
            livingEntity.yHeadRotO = cameraEntity.getYRot();
        }

        // collapse the eye offset so the entity position is the pose position
        cameraEntity.eyeHeight = 0.0001F;
    }

    public static void setupCameraEntityAsVRCamera(){
        VRRenderPass renderPass = VRRenderState.getRenderPass();
        if (renderPass == null) return;
        setupCameraEntity(
                ClientContext.localPlayer
                        .getPoseData(PlayerPoseType.RENDER)
                        .getCameraPose(renderPass)
        );
    }

    public static void restoreCameraEntity() {
        if (swapDepth > 1) {
            swapDepth--;
            return;
        }
        restoreAll();
    }

    public static void restoreAll() {
        swapDepth = 0;
        if (swappedEntity != null) {
            cameraEntityCache.apply(swappedEntity);
            swappedEntity = null;
        }
    }

    public static void restoreIfLeaked() {
        if (swappedEntity == null) {
            return;
        }
        VisorClientImpl.LOGGER.warn("Camera entity swap left open (depth {}), restoring", swapDepth);
        restoreAll();
    }

    public static void applyCachedCameraEntityPosition(Entity cameraEntity) {
        if (swappedEntity != null && cameraEntity == swappedEntity) {
            cameraEntityCache.apply(cameraEntity);
        }
    }

}
