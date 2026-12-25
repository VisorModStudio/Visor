package org.vmstudio.visor.core.client.render.decoration.effects.hand;

import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McDrawInputs;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McRenderPipeline;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McShaders;
import org.joml.*;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McVertexBuilder;
import org.vmstudio.visor.api.compatibility.multiversion.render.vertex.McVertexFormats;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGui;
import org.vmstudio.visor.api.compatibility.multiversion.util.McLightCoordsUtil;
import org.vmstudio.visor.api.compatibility.multiversion.render.vertex.McPoseStack;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import org.vmstudio.visor.api.client.ClientFeature;
import org.vmstudio.visor.api.client.player.pose.VRPlayerPoseClient;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.api.client.render.decoration.VRDecorator;
import org.vmstudio.visor.api.client.render.decoration.annotations.RegisterVRHandEffect;
import org.vmstudio.visor.api.client.render.decoration.effects.VRHandEffect;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.server.VRServerSettings;
import org.vmstudio.visor.compatibility.ShaderCompatHelper;
import org.vmstudio.visor.compatibility.sable.SableCompatHelper;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.utils.ClientUtils;
import org.vmstudio.visor.core.client.player.VRAimPicker;
import org.vmstudio.visor.core.client.render.camera.VRCameraOverlaps;
import org.vmstudio.visor.core.client.render.helpers.RenderPoseHelper;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McBlendFactor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11C;

import java.lang.Math;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

@RegisterVRHandEffect
public class HandEffectCrosshair extends VRHandEffect {
    public static final String ID = "crosshair";

    private static final Identifier ICONS_LOC = McGui.crosshairTexture();
    private static final float BASE_SCALE = 0.125f;
    private static final float UV_SIZE = McGui.crosshairUvSize();
    private static final float LIGHT_OFFSET = -0.01f;
    private static final float FULL_BRIGHTNESS = 1.0f;
    private static final float MISS_BRIGHTNESS = 0.5f;
    private static final float INACTIVE_BRIGHTNESS = 0.4f;

    private static final McRenderPipeline PIPELINE = McRenderPipeline
            .builder(McShaders.Core.RENDERTYPE_TEXT, McVertexFormats.POSITION_COLOR_TEX_LIGHTMAP, PrimitiveTopology.QUADS)
            .withDepthTest(GL11C.GL_ALWAYS)
            .withBlend(McBlendFactor.ONE_MINUS_DST_COLOR, McBlendFactor.ONE_MINUS_SRC_COLOR,
                    McBlendFactor.ONE, McBlendFactor.ZERO)
            .build();

    public HandEffectCrosshair(@NotNull VisorAddon owner) {
        super(owner);
    }



    @Override
    public void render(@NotNull HandType hand,
                       @NotNull VRRenderPass renderPass,
                       @NotNull PoseStack poseStack,
                       boolean guiHand,
                       float partialTicks) {

        // --- Prepare variables ---
        VRPlayerPoseClient pose = ClientContext.localPlayer.getPoseData(PlayerPoseType.RENDER);
        var aimHitPos = VRAimPicker.getAimHitPos(hand);
        if (aimHitPos == null) {
            return;
        }
        HitResult handHit = VRAimPicker.getHandHitResult(hand);
        var rawCross = aimHitPos.toVector3f();
        var aim = rawCross.sub(pose.getHand(hand).getPosition(), new Vector3f());
        float worldScale = (float)Math.sqrt(pose.getWorldScale());
        float scale = BASE_SCALE * worldScale;

        // nudge back for correct lighting
        var crossPos = rawCross.add(aim.normalize().mul(LIGHT_OFFSET));

        float brightness = (handHit == null || handHit.getType() == HitResult.Type.MISS)
                ? MISS_BRIGHTNESS
                : FULL_BRIGHTNESS;
        if (hand != ClientContext.localPlayer.getActiveHand()) {
            brightness *= INACTIVE_BRIGHTNESS;
        }
        int light = MC.level == null
                ? McLightCoordsUtil.fullBrightLight()
                : ClientUtils.packedLightWithFloor(
                        MC.level,
                        BlockPos.containing(crossPos.x, crossPos.y, crossPos.z),
                        ShaderCompatHelper.minShaderLight());

        McVertexBuilder buf = McVertexBuilder.get();

        // --- Pose setup ---
        poseStack.pushPose();
        poseStack.setIdentity();
        RenderPoseHelper.applyCameraOrientation(renderPass, poseStack);

        Vector3fc camPos = RenderPoseHelper.getCameraPosition(renderPass, pose);
        Vector3f translate = crossPos.sub(camPos);
        poseStack.translate(translate.x, translate.y, translate.z);

        applyCrossHairRotation(poseStack, hand, pose, handHit);

        poseStack.scale(scale, scale, scale);

        // --- Render ---
        buf.begin(PIPELINE);
        Matrix4f mat = poseStack.last().pose();

        buf.vertex(mat, -1f, 1f, 0f)
                .color(brightness, brightness, brightness, 1f)
                .uv(UV_SIZE, 0f)
                .uv2(light)
                .endVertex();
        buf.vertex(mat, 1f, 1f, 0f)
                .color(brightness, brightness, brightness, 1f)
                .uv(0f, 0f)
                .uv2(light)
                .endVertex();
        buf.vertex(mat, 1f, -1f, 0f)
                .color(brightness, brightness, brightness, 1f)
                .uv(0f, UV_SIZE)
                .uv2(light)
                .endVertex();
        buf.vertex(mat, -1f, -1f, 0f)
                .color(brightness, brightness, brightness, 1f)
                .uv(UV_SIZE, UV_SIZE)
                .uv2(light)
                .endVertex();

        buf.draw(new McDrawInputs().texture(0, ICONS_LOC).lightmap());

        // --- Restore pose ---
        poseStack.popPose();
    }

    private void applyCrossHairRotation(PoseStack poseStack,
                                        HandType hand,
                                        VRPlayerPoseClient pose,
                                        HitResult hit) {
        float yaw = pose.getHand(hand).getYawDegrees();

        if (hit instanceof BlockHitResult bhr && bhr.getType() != HitResult.Type.MISS) {
            if (SableCompatHelper.isLoaded()) {
                Quaterniond subLevelOrientation = SableCompatHelper.getSubLevelOrientation(MC.level, hit.getLocation());
                if (subLevelOrientation != null) {
                    yaw = 0; // otherwise vertical alignment on block would be broken
                    McPoseStack.rotate(poseStack,
                            new Quaternionf(
                                    (float) subLevelOrientation.x,
                                    (float) subLevelOrientation.y,
                                    (float) subLevelOrientation.z,
                                    (float) subLevelOrientation.w
                            )
                    );
                }
            }

            switch (bhr.getDirection()) {
                case DOWN -> {
                    rotateInDegrees(poseStack, yaw, 0, 1, 0);
                    rotateInDegrees(poseStack, -90, 1, 0, 0);
                }
                case UP -> {
                    rotateInDegrees(poseStack, -yaw, 0, 1, 0);
                    rotateInDegrees(poseStack,  90, 1, 0, 0);
                }
                case WEST -> rotateInDegrees(poseStack,  90, 0, 1, 0);
                case EAST -> rotateInDegrees(poseStack, -90, 0, 1, 0);
                case SOUTH -> rotateInDegrees(poseStack, 180, 0, 1, 0);
                default -> {}
            }
        } else {
            rotateInDegrees(poseStack, -yaw,   0, 1, 0);
            rotateInDegrees(poseStack, -pose.getHand(hand).getPitchDegrees(), 1, 0, 0);
        }
    }

    private void rotateInDegrees(PoseStack pose, float angle, float x, float y, float z) {
        McPoseStack.rotate(pose, new Quaternionf(new AxisAngle4f(
                angle * Mth.DEG_TO_RAD, x, y, z
        )));
    }

    @Override
    public boolean isVisible(@NotNull VRDecorator currentDecorator,
                             @NotNull HandType hand,
                             boolean guiHand) {
        if(guiHand){
            return false;
        }
        if(hand != ClientContext.localPlayer.getActiveHand()){
            if(!VRServerSettings.isTwoHandedVR()){
                return false;
            }
            if(VRAimPicker.getAimHitPos(hand) == null){
                return false;
            }
        }
        boolean insideBlock = VRCameraOverlaps.isInBlock();
        if(insideBlock){
            return false;
        }
        return ClientContext.visor.isFeatureEnabled(ClientFeature.AIM_EFFECTS);
    }


    @Override
    public @NotNull String getId() {
        return ID;
    }

}
