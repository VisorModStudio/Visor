package org.vmstudio.visor.core.client.render.decoration.effects.debug;

import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.render.decoration.annotations.RegisterVRGameEffect;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.player.pose.LocalPlayerPose;
import org.vmstudio.visor.core.client.provider.openxr.XrProvider;


@RegisterVRGameEffect
public class DebugMarkerPlayArea extends DebugMarker {
    private static final int QUERY_INTERVAL_TICKS = 20;

    private static final float LINE_HALF_THICK = 0.006f;
    private static final float HEAD_CROSS_SIZE = 0.1f;
    private static final AtumColor BOUNDARY_COLOR = AtumColor.immutable(255, 190, 60);
    private static final AtumColor HEAD_COLOR = AtumColor.immutable(225, 225, 235);

    @Nullable
    private Vector2f size;
    private int nextQueryTick;

    public DebugMarkerPlayArea(@NotNull VisorAddon owner) {
        super(owner, "play_area");
    }

    @Override
    protected void draw(@NotNull DebugLines lines, @NotNull LocalPlayerPose renderPose) {
        if (VisorState.TICK_COUNT >= nextQueryTick) {
            nextQueryTick = VisorState.TICK_COUNT + QUERY_INTERVAL_TICKS;
            size = ((XrProvider) ClientContext.visor.getVrProvider()).queryPlayArea();
        }

        Vec3 middle = floorPoint(renderPose, 0, 0);
        lines.axes(middle, AXIS_LENGTH, LINE_HALF_THICK,
                floorPoint(renderPose, 1, 0).subtract(middle).normalize(),
                new Vec3(0, 1, 0),
                floorPoint(renderPose, 0, 1).subtract(middle).normalize());

        Vector3fc head = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM).getHmd().getPosition();
        lines.beam(floorPoint(renderPose, head.x() - HEAD_CROSS_SIZE, head.z()),
                floorPoint(renderPose, head.x() + HEAD_CROSS_SIZE, head.z()), LINE_HALF_THICK, HEAD_COLOR);
        lines.beam(floorPoint(renderPose, head.x(), head.z() - HEAD_CROSS_SIZE),
                floorPoint(renderPose, head.x(), head.z() + HEAD_CROSS_SIZE), LINE_HALF_THICK, HEAD_COLOR);

        if (size != null) {
            float x = size.x / 2;
            float z = size.y / 2;
            Vec3 backLeft = floorPoint(renderPose, -x, z);
            Vec3 backRight = floorPoint(renderPose, x, z);
            Vec3 frontRight = floorPoint(renderPose, x, -z);
            Vec3 frontLeft = floorPoint(renderPose, -x, -z);
            lines.beam(backLeft, backRight, LINE_HALF_THICK, BOUNDARY_COLOR);
            lines.beam(backRight, frontRight, LINE_HALF_THICK, BOUNDARY_COLOR);
            lines.beam(frontRight, frontLeft, LINE_HALF_THICK, BOUNDARY_COLOR);
            lines.beam(frontLeft, backLeft, LINE_HALF_THICK, BOUNDARY_COLOR);
        }
    }

    private static Vec3 floorPoint(LocalPlayerPose renderPose, float x, float z) {
        return new Vec3(renderPose.convertPositionFrom(PlayerPoseType.ROOM, new Vector3f(x, 0, z)));
    }
}
