package org.vmstudio.visor.core.client.render.decoration.effects.debug;

import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.render.decoration.annotations.RegisterVRGameEffect;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.common.player.VRPose;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.player.VRAimPicker;
import org.vmstudio.visor.core.client.player.pose.LocalPlayerPose;


@RegisterVRGameEffect
public class DebugMarkerHandAim extends DebugMarker {
    private static final float RAY_HALF_THICK = 0.003f;
    private static final float RAY_LENGTH = 5.0f;
    private static final AtumColor HIT_COLOR = AtumColor.immutable(106, 227, 234);
    private static final AtumColor MISS_COLOR = AtumColor.immutable(150, 150, 160);

    public DebugMarkerHandAim(@NotNull VisorAddon owner) {
        super(owner, "hand_aim");
    }

    @Override
    protected void draw(@NotNull DebugLines lines, @NotNull LocalPlayerPose renderPose) {
        for (HandType hand : HandType.values()) {
            if (!ClientContext.rawPoseHandler.getControllerData(hand).isTracking()) {
                continue;
            }
            VRPose pose = renderPose.getHand(hand);
            Vec3 from = pose.getPositionVec3();
            Vec3 hit = VRAimPicker.getAimHitPos(hand);
            Vec3 to = hit != null ? hit : from.add(pose.getDirectionVec3().scale(RAY_LENGTH));
            lines.beam(from, to, RAY_HALF_THICK, hit != null ? HIT_COLOR : MISS_COLOR);
        }
    }
}
