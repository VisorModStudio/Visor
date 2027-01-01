package org.vmstudio.visor.api.client.gui.overlays.framework.screen;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.gui.overlays.VROverlayHelper;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.common.addon.component.ComponentPriority;
import org.vmstudio.visor.api.common.player.VRPose;

/**
 * The {@link VROverlayScreen} that serves as a room-relative panel.
 * <p>
 *     It opens near the player
 *     and stays there unaffected by the world coordinates
 * </p>
 */
public abstract class VROverlayRoomPanel extends VROverlayScreen {

    protected Vector3fc relativePosition;
    protected Matrix4f relativeRotation;

    protected VROverlayRoomPanel(@NotNull VisorAddon owner,
                                 @NotNull String id,
                                 float overlayScale) {
        super(owner, id, ComponentPriority.NORMAL, overlayScale);
    }

    protected abstract void orient();

    protected final void positionAt(float distance) {
        VRPose head = VisorAPI.client().getVRLocalPlayer().getPoseData(PlayerPoseType.ROOM).getHmd();
        Vector3f ahead = new Vector3f(head.getDirection());
        ahead.y = 0;
        if (ahead.lengthSquared() < 1.0e-4f) {
            ahead.set(0, 0, -1);
        }
        ahead.normalize(distance);

        relativePosition = head.getPosition().add(ahead, new Vector3f());
        relativeRotation = new Matrix4f().rotationY(
                (float) (Math.PI + Mth.atan2(ahead.x, ahead.z))
        );
    }

    @Override
    protected void onUpdatePose(float partialTicks) {
        if (relativePosition == null) {
            orient();
        }
        VROverlayHelper.applyRelativePose(
                this,
                getPose().getScale(),
                relativePosition, relativeRotation
        );
    }

    @Override
    protected void onStoppedDragging() {
        var roomPose = VisorAPI.client().getVRLocalPlayer().getPoseData(PlayerPoseType.ROOM);
        relativePosition = roomPose.convertPositionFrom(
                PlayerPoseType.RENDER,
                getPose().getPosition()
        );
        relativeRotation = roomPose.convertRotationFrom(
                PlayerPoseType.RENDER,
                getPose().getRotation()
        );
    }

    @Override
    protected void onVisibilityChanged() {
        if (isVisible()) {
            orient();
        }
    }

    @Override
    public boolean isInViewDistance() {
        return true;
    }

    @Override
    public boolean supportsLight() {
        return false;
    }

    @Override
    public boolean supportsDragging() {
        return true;
    }

    @Override
    public boolean supportsResizing() {
        return true;
    }
}
