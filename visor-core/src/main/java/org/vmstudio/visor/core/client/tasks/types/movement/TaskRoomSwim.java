package org.vmstudio.visor.core.client.tasks.types.movement;

import lombok.Getter;

import org.vmstudio.visor.api.client.ClientFeature;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.tasks.RegisterVisorTask;
import org.vmstudio.visor.api.client.tasks.TaskType;
import org.vmstudio.visor.api.client.tasks.VisorTask;

import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.common.utils.VRMathUtils;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.player.pose.LocalPlayerPose;

import org.vmstudio.visor.api.client.settings.VRClientSettings;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.core.client.utils.RoomTasksUtils;

import java.util.EnumSet;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

@RegisterVisorTask
public class TaskRoomSwim extends VisorTask {
    private static final String ID = "movement_room_swim";

    @Getter
    private static TaskRoomSwim instance;

    private static final float STROKE_GAIN = 1.3f;
    private static final float MOTION_RETENTION = 0.9f;
    private static final float SWIM_MOTION_SCALE = 0.12f;
    private static final float WATER_SPEED_CAP = 0.10f;
    private static final float WATER_SWIMMING_SPEED_CAP = 0.13f;
    private static final float LAVA_SPEED_CAP = 0.02f;
    private static final float LAVA_SWIMMING_SPEED_CAP = 0.03f;
    private static final float MIN_SWIM_THRESHOLD = 0.075f;
    private static final float SPRINTING_THRESHOLD = 0.115f;

    private Vector3fc motion = new Vector3f();
    private float lastDist;
    private final EnumSet<HandType> trackedHands = EnumSet.noneOf(HandType.class);


    public TaskRoomSwim(@NotNull VisorAddon owner) {
        super(owner);
        instance = this;
    }

    @Override
    protected void onRun(LocalPlayer player) {
        if (updateTrackedHands()) {
            this.lastDist = 0.0f;
        }

        LocalPlayerPose preTickPose = ClientContext.localPlayer
                .getPoseData(PlayerPoseType.TICK);
        var mainHand = preTickPose.getHand(
                trackedHands.contains(HandType.MAIN) ? HandType.MAIN : HandType.OFFHAND
        );
        var offhand = preTickPose.getHand(
                trackedHands.contains(HandType.OFFHAND) ? HandType.OFFHAND : HandType.MAIN
        );

        var mainHandPos = mainHand.getPosition();

        var betweenHandsPos = offhand.getPosition()
                .sub(mainHandPos, new Vector3f()).mul(0.5f)
                .add(mainHandPos);
        var headPivotPos = preTickPose.getHeadPivot()
                .sub(0.0f, RoomTasksUtils.CHEST_DROP, 0.0f, new Vector3f());

        final Vector3fc betweenHandsDir = betweenHandsPos
                .sub(headPivotPos, new Vector3f())
                .normalize()
                .add(preTickPose.getHmd().getDirection())
                .mul(0.5f);

        var handsAim = mainHand.transformDirection(VRMathUtils.FORWARD_VECTOR)
                .add(offhand.transformDirection(VRMathUtils.FORWARD_VECTOR))
                .mul(0.5f);

        float swimPower = handsAim.add(betweenHandsDir).length() / 2.0f;
        float handDistance = headPivotPos.distance(betweenHandsPos);
        float distanceDelta = this.lastDist - handDistance;

        if (distanceDelta > 0.0 && !trackedHands.isEmpty()) {
            Vector3f swimMotion = betweenHandsDir
                    .mul(distanceDelta * STROKE_GAIN * swimPower, new Vector3f());
            this.motion = this.motion.add(swimMotion.mul(SWIM_MOTION_SCALE), new Vector3f());
        }

        float maxSwimSpeed = getMaxSwimSpeed(player);
        float motionLength = this.motion.length();
        if (motionLength > maxSwimSpeed) {
            this.motion = this.motion.normalize(new Vector3f())
                .mul(maxSwimSpeed);
            motionLength = maxSwimSpeed;
        }

        this.lastDist = handDistance;

        player.setSwimming(motionLength > MIN_SWIM_THRESHOLD);
        player.setSprinting(motionLength > SPRINTING_THRESHOLD);
        player.push(this.motion.x(), this.motion.y(), this.motion.z());

        this.motion = this.motion.mul(MOTION_RETENTION, new Vector3f());
    }

    private boolean updateTrackedHands() {
        boolean changed = false;
        for (HandType hand : HandType.values()) {
            changed |= ClientContext.rawPoseHandler.getControllerData(hand).isTracking()
                    ? trackedHands.add(hand)
                    : trackedHands.remove(hand);
        }
        return changed;
    }

    @Override
    protected void onClear(@Nullable LocalPlayer player) {
        this.motion = new Vector3f();
        this.lastDist = 0.0f;
    }


    @Override
    public boolean isActive(LocalPlayer p) {
        if(!ClientContext.visor.isFeatureEnabled(ClientFeature.MOVEMENT_MODIFIERS)){
            return false;
        }
        if(!VRClientSettings.isRoomSwimEnabled()) return false;
        if (McMinecraftClient.screen() != null) return false;
        if (MC.gameMode == null) return false;
        if (p == null || !RoomTasksUtils.isBodyFree(p)) return false;
        if (ClientContext.localPlayer.isClimbing()) return false;
        if (p.zza != 0.0F || p.xxa != 0.0F) return false;
        return RoomTasksUtils.isSubmerged(p);
    }

    @Override
    public @NotNull TaskType getType() {
        return TaskType.VR_PLAYER_TICK;
    }

    @Override
    public @NotNull String getId() {
        return ID;
    }

    private float getMaxSwimSpeed(LocalPlayer player) {
        boolean swimmingPose = player.isSwimming() || player.getPose() == Pose.SWIMMING;
        if (player.isInLava()) {
            return swimmingPose ? LAVA_SWIMMING_SPEED_CAP : LAVA_SPEED_CAP;
        }
        return swimmingPose ? WATER_SWIMMING_SPEED_CAP : WATER_SPEED_CAP;
    }
}
