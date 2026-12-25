package org.vmstudio.visor.core.client.network;

import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiUtils;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.ModLoader;
import org.vmstudio.visor.api.client.player.body.VRBodyType;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.network.VisorChannel;
import org.vmstudio.visor.api.common.network.VisorCorePayloadID;
import org.vmstudio.visor.api.common.network.VisorNetwork;
import org.vmstudio.visor.api.common.network.buffer.PoseDataBuffer;
import org.vmstudio.visor.api.common.network.toserver.HandshakePayloadToServer;
import org.vmstudio.visor.api.common.network.VisorPayloadToServer;
import org.vmstudio.visor.api.common.network.toserver.vrstate.*;
import org.vmstudio.visor.api.common.player.VRPlayer;
import org.vmstudio.visor.api.compatibility.multiversion.util.McClientUtils;
import org.vmstudio.visor.api.server.VRServerSettings;
import org.vmstudio.visor.compatibility.RecorderModHelper;
import org.vmstudio.visor.compatibility.replaymod.ReplayCompatHelper;
import org.vmstudio.visor.core.client.player.VRClientPlayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.common.addon.CoreAddonClient;
import org.vmstudio.visor.core.server.network.ServerPacketHandler;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class ClientNetworking {
    public static VisorChannel CHANNEL;

    @Getter
    private static boolean serverSupportsVisor = false;

    private static float heightLastSent = VRPlayer.DEFAULT_FULL_HEIGHT;
    private static float worldScaleLastSent = 1.0F;
    private static float rotationYLastSent = 0;
    private static int offhandSlotLastSent = -1;
    private static float gunAngleLastSent = VRPlayer.DEFAULT_GUN_ANGLE;

    private static boolean leftHandedLastSent = false;
    private static HandType activeHandLastSent = HandType.MAIN;
    private static VRBodyType vrBodyLastSent = null;
    private static boolean overlayFocusedLastSent = false;


    private static boolean recording;

    public static void createClientChannel(@NotNull CoreAddonClient coreAddon){
        CHANNEL =  VisorChannel.builder(
                coreAddon,
                VisorNetwork.CORE_CHANNEL_ID,
                VisorNetwork.CORE_NETWORK_VERSION
        ).toClient(
                (id, buffer)->{
                    VisorCorePayloadID payloadId = VisorCorePayloadID.fromOrdinal(id);
                    return VisorCorePayloadID.readToClient(payloadId, buffer);
                },
                ClientPacketHandler::handlePacket
        ).toServer(
                (id, buffer)->{
                    VisorCorePayloadID payloadId = VisorCorePayloadID.fromOrdinal(id);
                    return VisorCorePayloadID.readToServer(payloadId, buffer);
                },
                ServerPacketHandler::handlePacket
        ).build();
        VisorNetwork.registerChannel(CHANNEL);
    }


    public static void sendVRPacket(VisorPayloadToServer payload) {
        if (MC.getConnection() == null) return;
        if(RecorderModHelper.isLoaded()){
            RecorderModHelper.storeVisorPacketLocal(CHANNEL, payload);
        }
        if (!serverSupportsVisor) return;
        MC.getConnection().send(createVRPacket(payload));
    }

    public static void sendHandShake(HandshakePayloadToServer payload) {
        if (MC.getConnection() == null) return;
        MC.getConnection().send(createVRPacket(payload));
        if(!Minecraft.getInstance().isLocalServer()) {
            VRServerSettings.joinedDedicatedServer();
        }
    }

    public static Packet<?> createVRPacket(VisorPayloadToServer payload) {
        return ModLoader.get()
                .createPacketToServer(VisorNetwork.CORE_CHANNEL_ID, payload);
    }


    public static void sendLookPacket(Player player, Vec3 view) {
        float pitch = (float) Math.toDegrees(Math.asin(-view.y / view.length()));
        float yaw = (float) Math.toDegrees(Mth.atan2(-view.x, view.z));

        ((LocalPlayer) player).connection.send(
                McClientUtils.rotationPacket(player, yaw, pitch)
        );
    }

    public static void sendVRPlayerState() {
        ClientPacketListener connection = MC.getConnection();
        if (connection == null) {
            return;
        }

        if(!serverSupportsVisor && !RecorderModHelper.isRecording()){
            return;
        }

        var localPlayer = ClientContext.localPlayer;
        float height = Math.round(localPlayer.getModelHeight() * 100f) / 100f;
        if (height != heightLastSent) {
            sendVRPacket(
                    new FullHeightPayloadToServer(
                            height
                    )

            );
            heightLastSent = height;
        }

        float worldScale = localPlayer.getPoseData(PlayerPoseType.TICK).getWorldScale();
        if (worldScale != worldScaleLastSent) {
            sendVRPacket(
                    new WorldScalePayloadToServer(worldScale)
            );
            worldScaleLastSent = worldScale;
        }
        float rotationY = localPlayer.getPoseData(PlayerPoseType.TICK).getRotationY();
        if(rotationY != rotationYLastSent){
            sendVRPacket(
                    new RotationYPayloadToServer(rotationY)
            );
            rotationYLastSent = rotationY;
        }

        boolean leftHanded = localPlayer.isLeftHanded();
        if(leftHanded != leftHandedLastSent){
            sendVRPacket(
                    new LeftHandedPayloadToServer(leftHanded)
            );
            leftHandedLastSent = leftHanded;
        }

        HandType activeHamd = localPlayer.getActiveHand();
        if(activeHamd != activeHandLastSent){
            sendVRPacket(
                    new ActiveHandPayloadToServer(activeHamd == HandType.MAIN)
            );
            activeHandLastSent = activeHamd;
        }

        int offhandSlot = localPlayer.getOffhandSlot();
        if(offhandSlot != offhandSlotLastSent){
            sendVRPacket(
                    new OffhandSlotPayloadToServer(offhandSlot)
            );
            offhandSlotLastSent = offhandSlot;
        }

        float gunAngle = localPlayer.getGunAngle();
        if(gunAngle != gunAngleLastSent){
            sendVRPacket(
                    new GunAnglePayloadToServer(gunAngle)
            );
            gunAngleLastSent = gunAngle;
        }

        VRBodyType vrBody = localPlayer.getBodyType();
        if(vrBody != vrBodyLastSent){
            sendVRPacket(
                    new VRBodyTypePayloadToServer(vrBody.getId())
            );
            vrBodyLastSent = vrBody;
        }

        boolean overlayFocused = localPlayer.isOverlayFocused();
        if(overlayFocused != overlayFocusedLastSent){
            sendVRPacket(
                    new OverlayFocusedPayloadToServer(overlayFocused)
            );
            overlayFocusedLastSent = overlayFocused;
        }

        PoseDataBuffer vrPlayerState = PoseDataBuffer.create(
                localPlayer
        );
        sendVRPacket(
                new PoseDataPayloadToServer(vrPlayerState)
        );

    }


    // replaymod only, flashback gets the same data through writeCustomSnapshot
    public static void tickRecording() {
        boolean modRecording = ReplayCompatHelper.isRecording();
        if(modRecording && !recording){
            recording = true;
            RecorderModHelper.collectInitPayloads(payload -> RecorderModHelper.storePacket(CHANNEL, payload));
        }else if(!modRecording){
            recording = false;
        }
    }

    protected static void receivedHandShake(){
        if (!Minecraft.getInstance().isLocalServer()) {
            McGuiUtils.addChatMessage(McMinecraftClient.chat(),
                    Component.translatable(
                            "visor.messages.server_supports"
                    )
            );
        }
        serverSupportsVisor = true;
        // recording could've updated these already, the server still has to get them
        resetLastSent();
    }

    public static void dispose(){
        serverSupportsVisor = false;
        resetLastSent();
        recording = false;
        VRClientPlayers.dispose();
    }

    private static void resetLastSent(){
        heightLastSent = VRPlayer.DEFAULT_FULL_HEIGHT;
        gunAngleLastSent = VRPlayer.DEFAULT_GUN_ANGLE;
        worldScaleLastSent = 1.0F;
        offhandSlotLastSent = -1;
        vrBodyLastSent = null;
        leftHandedLastSent = false;
        activeHandLastSent = HandType.MAIN;
        rotationYLastSent = 0;
        overlayFocusedLastSent = false;
    }

}
