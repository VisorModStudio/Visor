package org.vmstudio.visor.core.client.render.decoration.effects.debug;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.render.decoration.annotations.RegisterVRGameEffect;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.common.player.VRPose;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.player.pose.LocalPlayerPose;


@RegisterVRGameEffect
public class DebugMarkerHandPose extends DebugMarker {
    private static final float AXIS_HALF_THICK = 0.003f;

    public DebugMarkerHandPose(@NotNull VisorAddon owner) {
        super(owner, "hand_pose");
    }

    @Override
    protected void draw(@NotNull DebugLines lines, @NotNull LocalPlayerPose renderPose) {
        for (HandType hand : HandType.values()) {
            if (ClientContext.rawPoseHandler.getControllerData(hand).isTracking()) {
                drawAxes(lines, renderPose.getHand(hand), AXIS_LENGTH);
                drawAxes(lines, renderPose.getGripHand(hand), AXIS_LENGTH / 2);
            }
        }
    }

    private static void drawAxes(DebugLines lines, VRPose pose, float length) {
        Vec3 center = pose.getPositionVec3();
        lines.axes(center, length, AXIS_HALF_THICK,
                pose.transformDirectionVec3(AXIS_X),
                pose.transformDirectionVec3(AXIS_Y),
                pose.transformDirectionVec3(AXIS_Z));
    }
}
