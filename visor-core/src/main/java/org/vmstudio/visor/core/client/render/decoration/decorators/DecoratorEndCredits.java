package org.vmstudio.visor.core.client.render.decoration.decorators;

import com.mojang.blaze3d.vertex.PoseStack;
import org.vmstudio.visor.api.client.render.decoration.VRDecorator;
import org.vmstudio.visor.api.client.render.decoration.annotations.RegisterVRDecorator;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.common.addon.component.ComponentPriority;
import org.vmstudio.visor.api.compatibility.multiversion.McDeltaTracker;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McGlState;
import org.vmstudio.visor.core.client.render.VRRenderState;
import org.vmstudio.visor.core.client.render.decoration.decorators.endcredits.VREndFloor;
import org.vmstudio.visor.core.client.render.decoration.decorators.endcredits.VREndVoid;
import org.vmstudio.visor.core.client.render.helpers.RenderEffectsHelper;
import org.vmstudio.visor.core.client.render.helpers.RenderPoseHelper;
import org.vmstudio.visor.core.client.render.helpers.RenderStateHelper;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11C;

import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

@RegisterVRDecorator
public class DecoratorEndCredits extends VRDecorator {
    public static final String ID = "end_credits";

    private static final float TICKS_PER_SECOND = 20.0f;

    private static final float FADE_SECONDS = 1.2f;
    private static final float SCENE_START = 0.5f;

    private static final float DRIFT_DEG_PER_SECOND = 1.0f;

    private static final float PORTAL_TICKS_PER_SECOND = 60.0f;

    private float fade;
    private float driftDegree;
    private float portalTicks;

    public DecoratorEndCredits(@NotNull VisorAddon owner) {
        super(owner, ID);
    }

    @Override
    public void init() {
        super.init();
        fade = 0.0f;
        driftDegree = 0.0f;
        portalTicks = 0.0f;
    }

    @Override
    public void tick() {
    }

    @Override
    public void updateRenderState() {
        float seconds = McDeltaTracker.deltaFrameTicks() / TICKS_PER_SECOND;
        fade = Math.min(1.0f, fade + seconds / FADE_SECONDS);
        driftDegree += seconds * DRIFT_DEG_PER_SECOND;
        portalTicks += seconds * PORTAL_TICKS_PER_SECOND;
    }

    @Override
    public void renderAfterWorld(@NotNull PoseStack poseStack, float partialTicks) {
        McMinecraftClient.profiler().push("end credits scene");
        if (fade >= SCENE_START) {
            renderScene(poseStack);
        }
        RenderEffectsHelper.renderInBlockEffect(veilAlpha());
        RenderStateHelper.restoreAfterExternalRender();
        McMinecraftClient.profiler().pop();
    }

    private void renderScene(PoseStack poseStack) {
        poseStack.pushPose();
        poseStack.setIdentity();
        RenderPoseHelper.applyCameraOrientation(VRRenderState.getRenderPass(), poseStack);

        McGlState.clear(GL11C.GL_DEPTH_BUFFER_BIT);
        VREndVoid.render(poseStack, driftDegree * Mth.DEG_TO_RAD, portalTicks);
        VREndFloor.render(poseStack);

        poseStack.popPose();
    }

    private float veilAlpha() {
        return fade < SCENE_START
                ? fade / SCENE_START
                : (1.0f - fade) / (1.0f - SCENE_START);
    }

    @Override
    public boolean canActivate() {
        return MC.level != null
                && McMinecraftClient.screen() instanceof WinScreen;
    }

    @Override
    public List<String> gameEffects() {
        return List.of();
    }

    @Override
    public List<String> handEffects() {
        return List.of();
    }

    @Override
    public @NotNull ComponentPriority getPriority() {
        return ComponentPriority.NORMAL;
    }
}
