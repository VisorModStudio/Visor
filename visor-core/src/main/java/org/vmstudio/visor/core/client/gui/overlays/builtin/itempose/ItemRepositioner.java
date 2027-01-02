package org.vmstudio.visor.core.client.gui.overlays.builtin.itempose;

import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.util.Util;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.vmstudio.visor.api.client.events.SwingBlockVREvent;
import org.vmstudio.visor.api.client.events.SwingEntityVREvent;
import org.vmstudio.visor.api.client.events.gui.CursorFocusChangedVREvent;
import org.vmstudio.visor.api.client.events.input.ActionButtonVREvent;
import org.vmstudio.visor.api.client.events.render.RenderFrameStartedVREvent;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.render.decoration.hand.VRHandItemPose;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.eventbus.listener.VREventHandler;
import org.vmstudio.visor.api.common.eventbus.listener.VREventListener;
import org.vmstudio.visor.api.common.player.VRPose;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.input.actions.ActionLeftMouse;
import org.vmstudio.visor.core.client.settings.itemposes.ItemIdentity;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseOffset;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseSettings;

import java.util.Map;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;


public class ItemRepositioner implements VREventListener {
    private final Map<HandType, HeldItemIdentity> heldIdentities;

    @Getter @Setter
    private boolean triggerMovesItems = true;

    private @Nullable HandType hand;
    private ItemIdentity identity;
    private Matrix4f itemPoseInRoom;
    private ItemPoseOffset offsetBefore;
    private long startedAt;

    public ItemRepositioner(@NotNull Map<HandType, HeldItemIdentity> heldIdentities) {
        this.heldIdentities = heldIdentities;
    }


    @VREventHandler
    public void onLeftMouseAction(@NotNull ActionButtonVREvent event) {
        if (!(event.getActionButton() instanceof ActionLeftMouse action)) {
            return;
        }
        HandType actionHand = action.getHandType();
        if (!event.isPressEvent()) {
            if (actionHand == hand) {
                stop();
                event.setCanceled(true);
            }
            return;
        }
        if (!triggerMovesItems
                || McMinecraftClient.screen() != null
                || ClientContext.cursorHandler.isHandFocused(actionHand)
                || !canMoveItem(actionHand)) {
            return;
        }
        if (hand == null) {
            start(actionHand);
        }
        event.setCanceled(true);
    }

    @VREventHandler
    public void onFrameStarted(@NotNull RenderFrameStartedVREvent event) {
        if (hand == null || MC.player == null) {
            return;
        }
        ItemStack held = MC.player.getItemInHand(hand.asInteractionHand());
        if (!identity.equals(heldIdentities.get(hand).getChosen()) || !identity.matches(held)) {
            stop();
            return;
        }
        if (!ClientContext.rawPoseHandler.getControllerData(hand).isTracking()) {
            return;
        }

        Matrix4f offset = getItemAnchorInRoom(hand).invert().mul(itemPoseInRoom);
        getItemPoseSettings().set(identity, new ItemPoseOffset(
                offset.getTranslation(new Vector3f()),
                offset.getUnnormalizedRotation(new Quaternionf()),
                getItemPoseSettings().get(held).scale()
        ).forArm(getArm(hand)));
    }

    @VREventHandler
    public void onCursorFocusChanged(@NotNull CursorFocusChangedVREvent event) {
        if (event.getHand() == hand) {
            event.setCanceled(true);
        }
    }

    @VREventHandler
    public void onSwingEntity(@NotNull SwingEntityVREvent event) {
        if (event.getHand() == hand) {
            event.setCanceled(true);
        }
    }

    @VREventHandler
    public void onSwingBlock(@NotNull SwingBlockVREvent event) {
        if (event.getHand() == hand) {
            event.setCanceled(true);
        }
    }


    private void start(HandType hand) {
        this.hand = hand;
        identity = heldIdentities.get(hand).getChosen();
        offsetBefore = getItemPoseSettings().get(identity);
        ItemPoseOffset offset = getItemPoseSettings().get(MC.player.getItemInHand(hand.asInteractionHand()));
        itemPoseInRoom = getItemAnchorInRoom(hand).mul(offset.forArm(getArm(hand)).toMatrix());
        startedAt = Util.getMillis();
        ClientContext.inputManager.triggerHapticPulseClick(hand);
    }

    public void stop() {
        if (hand == null) {
            return;
        }
        //stopped early, so, cancel the changes
        if (Util.getMillis() - startedAt < 200) {
            getItemPoseSettings().set(identity, offsetBefore);
        }
        getItemPoseSettings().save();
        ClientContext.inputManager.triggerHapticPulseClick(hand);
        hand = null;
    }



    public boolean canMoveItem(@NotNull HandType hand) {
        ItemStack held = MC.player.getItemInHand(hand.asInteractionHand());
        if (held.isEmpty()) {
            return false;
        }
        VRHandItemPose itemPose = ClientContext.handRenderer.findItemPose(MC.player, hand, held);
        return itemPose != null && itemPose.isAdjustable(MC.player, hand, held);
    }



    private static Matrix4f getItemAnchorInRoom(HandType hand) {
        var roomPose = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM);
        VRPose handPose = ClientContext.localPlayer.getPoseData(PlayerPoseType.RENDER)
                .getBody().getHand(hand).getPose();
        PoseStack anchor = new PoseStack();
        ClientContext.handRenderer.applyItemAnchor(anchor);

        return new Matrix4f()
                .translation(roomPose.convertPositionFrom(PlayerPoseType.RENDER, handPose.getPosition()))
                .mul(roomPose.convertRotationFrom(PlayerPoseType.RENDER, handPose.getRotation()))
                .mul(anchor.last().pose());
    }

    private static HumanoidArm getArm(HandType hand) {
        return hand.asHumanoidArm(ClientContext.localPlayer.isLeftHanded());
    }

    private static ItemPoseSettings getItemPoseSettings() {
        return ClientContext.settingsManager.getItemPoseSettings();
    }
}
