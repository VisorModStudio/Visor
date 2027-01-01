package org.vmstudio.visor.core.client.debug.info;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.client.gui.overlays.VROverlay;
import org.vmstudio.visor.api.client.input.action.VRAction;
import org.vmstudio.visor.api.client.input.action.VRActionSet;
import org.vmstudio.visor.api.client.input.action.framework.VRActionButton;
import org.vmstudio.visor.api.client.input.action.framework.VRActionVec2;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.player.VRBodyPartType;
import org.vmstudio.visor.api.common.player.VRPose;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.player.VRAimPicker;
import org.vmstudio.visor.core.client.player.VRLocalPlayerImpl;
import org.vmstudio.visor.core.client.player.pose.LocalPlayerPose;

import java.util.List;
import java.util.Locale;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class DebugInfoTracking implements DebugInfo {

    @Override
    public @NotNull String getTitle() {
        return "Tracking";
    }

    @Override
    public void collect(@NotNull DebugRows rows) {
        if (VisorState.get().isNotActive()) {
            rows.section("Devices").alert("VR", "not active");
            return;
        }
        collectDevices(rows);
        if (MC.player != null && MC.level != null) {
            collectAim(rows);
            collectPlayer(rows);
            collectHeldItems(rows);
        }
        // last, its rows come and go
        collectButtons(rows);
    }

    private void collectDevices(DebugRows rows) {
        var rawPoses = ClientContext.rawPoseHandler;
        LocalPlayerPose roomPose = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM);
        var profile = ClientContext.inputManager.getActiveProfile();

        rows.section("VR Devices");
        addDevice(rows, "Headset", rawPoses.getHmdData().isTracking(), roomPose.getHmd());
        for (HandType hand : HandType.values()) {
            addDevice(rows, label(hand), rawPoses.getControllerData(hand).isTracking(), roomPose.getHand(hand));
        }
        rows.row("Controllers", profile == null ? "none" : profile.name());

        List<VRBodyPartType> trackerTypes = roomPose.getTrackers().getActiveTrackersType();
        List<VRPose> trackerPoses = roomPose.getTrackers().getActiveTrackersPose();
        if (trackerTypes.isEmpty()) {
            rows.row("Body trackers", "none");
        }
        for (int i = 0; i < trackerTypes.size(); i++) {
            addDevice(rows, "Tracker, " + label(trackerTypes.get(i)), true, trackerPoses.get(i));
        }
        rows.row("Finger tracking", rawPoses.getHandsData().isTracking() ? "on" : "off");

        var treadmill = ClientContext.localPlayer.getTreadmill();
        if (treadmill.isActive()) {
            rows.row("Treadmill", DebugRows.format("%.2f m/s", treadmill.getSpeed()));
        }
    }

    private void collectButtons(DebugRows rows) {
        rows.section("VR Actions");
        VRActionSet activeSet = ClientContext.inputManager.getActiveSet();
        if (activeSet == null) {
            rows.row("Action set", "none");
            return;
        }
        rows.row("Action set", activeSet.getId());
        for (VRAction action : activeSet.getActions()) {
            if (action instanceof VRActionButton button && button.isPressed()) {
                rows.row(button.getId(), "pressed");
            } else if (action instanceof VRActionVec2 stick && stick.getState().lengthSquared() > 0) {
                rows.row(stick.getId(), DebugRows.format("%.2f / %.2f", stick.getState().x, stick.getState().y));
            }
        }
    }

    private void collectAim(DebugRows rows) {
        rows.section("Aim");
        for (HandType hand : HandType.values()) {
            VROverlay overlay = ClientContext.cursorHandler.getFocusedOverlay(hand, false);
            rows.row(label(hand), overlay != null
                    ? "overlay " + overlay.getId()
                    : describeHit(VRAimPicker.getHandHitResult(hand), hand));
        }
        rows.row("Active hand", ClientContext.localPlayer.getActiveHand());
    }

    private void collectPlayer(DebugRows rows) {
        VRLocalPlayerImpl player = ClientContext.localPlayer;
        Vector3fc head = player.getPoseData(PlayerPoseType.TICK).getHmd().getPosition();

        rows.section("Player");
        rows.row("Body", player.getBodyType().getId());
        rows.row("Height", DebugRows.format("%.0f cm", player.getFullHeight() * 100));
        rows.row("Posture", player.isCrawling() ? "crawling" : player.isClimbing() ? "climbing"
                : MC.player.isShiftKeyDown() ? "sneaking" : "standing");
        rows.row("Head beside the player", DebugRows.format("%.2f m",
                Math.hypot(head.x() - MC.player.getX(), head.z() - MC.player.getZ())
        ));
        rows.row("Room Rotation", DebugRows.format("%.0f deg", Math.toDegrees(player.getRotationY())));
        rows.row("World scale", DebugRows.format("%.2f", player.getWorldScale()));
    }

    private void collectHeldItems(DebugRows rows) {
        rows.section("Held Items");
        for (HandType hand : HandType.values()) {
            ItemStack held = MC.player.getItemInHand(hand.asInteractionHand());
            if (held.isEmpty()) {
                rows.row(label(hand), "nothing");
                continue;
            }
            PoseStack poseStack = new PoseStack();
            ClientContext.handRenderer.applyItemHandPose(MC.player, hand, held, poseStack, 0, 1);
            Matrix4f pose = poseStack.last().pose();
            Vector3f translate = pose.getTranslation(new Vector3f());
            Vector3f angles = pose.getUnnormalizedRotation(new Quaternionf())
                    .getEulerAnglesZYX(new Vector3f())
                    .mul(Mth.RAD_TO_DEG);

            rows.row(label(hand), BuiltInRegistries.ITEM.getKey(held.getItem()));
            rows.row("Translate", DebugRows.format("%.3f / %.3f / %.3f", translate.x, translate.y, translate.z));
            rows.row("Yaw, pitch, roll", DebugRows.format("%.0f / %.0f / %.0f", angles.x, angles.y, angles.z));
            rows.row("Scale", DebugRows.format("%.2f", pose.getScale(new Vector3f()).x));
        }
    }

    private static void addDevice(DebugRows rows, String label, boolean tracking, VRPose pose) {
        Vector3fc position = pose.getPosition();
        rows.add(label, tracking
                ? DebugRows.format("%.2f / %.2f / %.2f", position.x(), position.y(), position.z())
                : "not tracked", !tracking);
    }

    private static String label(HandType hand) {
        return DebugRows.format("%s, %s",
                hand == HandType.MAIN ? "Main hand" : "Offhand",
                hand.asControllerType(ClientContext.localPlayer.isLeftHanded()).name().toLowerCase(Locale.ROOT)
        );
    }

    private static String label(VRBodyPartType bodyPart) {
        return bodyPart.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private static String describeHit(@Nullable HitResult hit, HandType hand) {
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            return "nothing in reach";
        }
        Object target = null;
        if (hit instanceof BlockHitResult blockHit) {
            target = BuiltInRegistries.BLOCK.getKey(MC.level.getBlockState(blockHit.getBlockPos()).getBlock());
        } else if (hit instanceof EntityHitResult entityHit) {
            target = EntityType.getKey(entityHit.getEntity().getType());
        }
        VRPose handPose = ClientContext.localPlayer.getPoseData(PlayerPoseType.RENDER).getHand(hand);
        return DebugRows.format("%s, %.1f m", target, hit.getLocation().distanceTo(handPose.getPositionVec3()));
    }
}
