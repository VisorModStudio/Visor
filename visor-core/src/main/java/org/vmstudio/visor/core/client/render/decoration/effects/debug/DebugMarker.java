package org.vmstudio.visor.core.client.render.decoration.effects.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.api.client.render.decoration.VRDecorator;
import org.vmstudio.visor.api.client.render.decoration.effects.VRGameEffect;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.player.pose.LocalPlayerPose;
import org.vmstudio.visor.core.client.render.helpers.RenderPoseHelper;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;


public abstract class DebugMarker extends VRGameEffect {
    protected static final float AXIS_LENGTH = 0.15f;
    protected static final Vector3fc AXIS_X = new Vector3f(1f, 0f, 0f);
    protected static final Vector3fc AXIS_Y = new Vector3f(0f, 1f, 0f);
    protected static final Vector3fc AXIS_Z = new Vector3f(0f, 0f, 1f);

    @Getter
    private final String id;

    @Getter
    private final Component name;

    protected DebugMarker(@NotNull VisorAddon owner, @NotNull String shape) {
        super(owner);
        this.id = "debug_" + shape;
        this.name = Component.translatable("visor.debug.marker." + shape);
        setEnabled(false);
    }

    protected abstract void draw(@NotNull DebugLines lines,
                                 @NotNull LocalPlayerPose renderPose);

    @Override
    public void render(@NotNull VRRenderPass renderPass,
                       @NotNull PoseStack poseStack,
                       float partialTicks) {
        LocalPlayerPose renderPose = ClientContext.localPlayer.getPoseData(PlayerPoseType.RENDER);

        poseStack.pushPose();
        poseStack.setIdentity();
        RenderPoseHelper.applyCameraOrientation(renderPass, poseStack);

        DebugLines lines = new DebugLines(
                poseStack.last().pose(),
                new Vec3((Vector3f) RenderPoseHelper.getCameraPosition(renderPass, renderPose))
        );
        draw(lines, renderPose);
        lines.draw();

        poseStack.popPose();
    }

    @Override
    public boolean isGlobal() {
        return true;
    }

    @Override
    public boolean isVisible(@NotNull VRDecorator currentDecorator) {
        return MC.player != null && MC.player.isAlive();
    }
}
