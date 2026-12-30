package org.vmstudio.visor.core.client.render.decoration.effects.debug;

import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.client.render.decoration.annotations.RegisterVRGameEffect;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.common.player.VRBodyPartType;
import org.vmstudio.visor.api.common.player.VRPose;
import org.vmstudio.visor.api.common.player.VRPoseTrackers;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.player.pose.LocalPlayerPose;

import java.util.EnumMap;
import java.util.List;


@RegisterVRGameEffect
public class DebugMarkerTrackers extends DebugMarker {
    private static final double FRONT_DISTANCE = 2.0;
    private static final int REANCHOR_INTERVAL_TICKS = 200;

    private static final float AXIS_HALF_THICK = 0.012f;
    private static final float BONE_HALF_THICK = 0.009f;
    private static final AtumColor BONE_COLOR = AtumColor.immutable(225, 225, 235);

    private static final EnumMap<VRBodyPartType, VRBodyPartType> BONE_PARENTS =
            new EnumMap<>(VRBodyPartType.class);

    static {
        BONE_PARENTS.put(VRBodyPartType.CHEST, VRBodyPartType.WAIST);

        BONE_PARENTS.put(VRBodyPartType.LEFT_SHOULDER, VRBodyPartType.CHEST);
        BONE_PARENTS.put(VRBodyPartType.LEFT_ELBOW, VRBodyPartType.LEFT_SHOULDER);
        BONE_PARENTS.put(VRBodyPartType.LEFT_WRIST, VRBodyPartType.LEFT_ELBOW);

        BONE_PARENTS.put(VRBodyPartType.RIGHT_SHOULDER, VRBodyPartType.CHEST);
        BONE_PARENTS.put(VRBodyPartType.RIGHT_ELBOW, VRBodyPartType.RIGHT_SHOULDER);
        BONE_PARENTS.put(VRBodyPartType.RIGHT_WRIST, VRBodyPartType.RIGHT_ELBOW);

        BONE_PARENTS.put(VRBodyPartType.LEFT_KNEE, VRBodyPartType.WAIST);
        BONE_PARENTS.put(VRBodyPartType.LEFT_ANKLE, VRBodyPartType.LEFT_KNEE);
        BONE_PARENTS.put(VRBodyPartType.LEFT_FOOT, VRBodyPartType.LEFT_ANKLE);

        BONE_PARENTS.put(VRBodyPartType.RIGHT_KNEE, VRBodyPartType.WAIST);
        BONE_PARENTS.put(VRBodyPartType.RIGHT_ANKLE, VRBodyPartType.RIGHT_KNEE);
        BONE_PARENTS.put(VRBodyPartType.RIGHT_FOOT, VRBodyPartType.RIGHT_ANKLE);
    }

    @Nullable
    private Vec3 anchorWorld;
    private float anchorYaw;
    private int lastAnchorTick;

    public DebugMarkerTrackers(@NotNull VisorAddon owner) {
        super(owner, "trackers");
    }

    @Override
    protected void draw(@NotNull DebugLines lines, @NotNull LocalPlayerPose renderPose) {
        EnumMap<VRBodyPartType, VRPose> active = collectActive(renderPose.getTrackers());
        if (active.isEmpty()) {
            return;
        }

        Vec3 hmdPos = renderPose.getHmd().getPositionVec3();
        float yaw = renderPose.getHmd().getYaw();
        updateAnchor(hmdPos, yaw);

        double deltaYaw = anchorYaw + Math.PI - yaw;
        double cos = Math.cos(deltaYaw);
        double sin = Math.sin(deltaYaw);

        for (var entry : active.entrySet()) {
            VRPose ancestor = findActiveAncestor(entry.getKey(), active);
            if (ancestor != null) {
                lines.beam(
                        project(entry.getValue().getPosition(), hmdPos, cos, sin),
                        project(ancestor.getPosition(), hmdPos, cos, sin),
                        BONE_HALF_THICK, BONE_COLOR
                );
            }
        }

        for (VRPose tracker : active.values()) {
            lines.axes(
                    project(tracker.getPosition(), hmdPos, cos, sin), AXIS_LENGTH, AXIS_HALF_THICK,
                    projectDir(tracker.transformDirection(AXIS_X), cos, sin),
                    projectDir(tracker.transformDirection(AXIS_Y), cos, sin),
                    projectDir(tracker.transformDirection(AXIS_Z), cos, sin)
            );
        }
    }

    private void updateAnchor(Vec3 hmdPos, float yaw) {
        if (anchorWorld != null && VisorState.TICK_COUNT - lastAnchorTick < REANCHOR_INTERVAL_TICKS) {
            return;
        }
        this.anchorWorld = hmdPos.add(
                -Math.sin(yaw) * FRONT_DISTANCE,
                0.0,
                Math.cos(yaw) * FRONT_DISTANCE
        );
        this.anchorYaw = yaw;
        this.lastAnchorTick = VisorState.TICK_COUNT;
    }

    private Vec3 project(Vector3fc worldPos, Vec3 hmdPos, double cos, double sin) {
        double rx = worldPos.x() - hmdPos.x;
        double ry = worldPos.y() - hmdPos.y;
        double rz = worldPos.z() - hmdPos.z;
        double x = rx * cos + rz * sin;
        double z = -rx * sin + rz * cos;
        return anchorWorld.add(x, ry, z);
    }

    private Vec3 projectDir(Vector3fc dir, double cos, double sin) {
        double x = dir.x() * cos + dir.z() * sin;
        double z = -dir.x() * sin + dir.z() * cos;
        return new Vec3(x, dir.y(), z);
    }

    private EnumMap<VRBodyPartType, VRPose> collectActive(VRPoseTrackers trackers) {
        EnumMap<VRBodyPartType, VRPose> active = new EnumMap<>(VRBodyPartType.class);
        List<VRPose> poses = trackers.getActiveTrackersPose();
        List<VRBodyPartType> types = trackers.getActiveTrackersType();
        int count = Math.min(poses.size(), types.size());
        for (int i = 0; i < count; i++) {
            active.put(types.get(i), poses.get(i));
        }
        return active;
    }

    @Nullable
    private VRPose findActiveAncestor(VRBodyPartType type,
                                      EnumMap<VRBodyPartType, VRPose> active) {
        VRBodyPartType parent = BONE_PARENTS.get(type);
        while (parent != null) {
            VRPose pose = active.get(parent);
            if (pose != null) {
                return pose;
            }
            parent = BONE_PARENTS.get(parent);
        }
        return null;
    }
}
