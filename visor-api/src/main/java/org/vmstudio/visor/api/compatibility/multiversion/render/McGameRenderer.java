package org.vmstudio.visor.api.compatibility.multiversion.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
//? if >=1.21 && <1.21.6 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [GameRenderer]
 */
@Facade
public final class McGameRenderer {
    private McGameRenderer() {
    }

    public static Camera mainCamera(GameRenderer self) {
        //? if >=26.2 {
        return self.mainCamera();
        //?} else {
        /*return self.getMainCamera();
        *///?}
    }

    public static void render(GameRenderer self,
                              float partialTicks,
                              long nanoTime,
                              boolean renderLevel) {
        //? if >=26.2 {
        Minecraft minecraft = Minecraft.getInstance();
        var deltaTracker = minecraft.getDeltaTracker();
        var profiler = McMinecraftClient.profiler();
        try (var mainThreadGizmos = minecraft.levelExtractor.collectPerFrameMainThreadGizmos()) {
            profiler.push("update");
            self.update(deltaTracker);
            profiler.popPush("extract");
            self.extract(deltaTracker, renderLevel);
            profiler.pop();
        }
        try (var renderThreadGizmos = minecraft.levelRenderer.collectPerFrameRenderThreadGizmos()) {
            //? if >=26.3 {
            self.render();
            //?} else {
            /*self.render(deltaTracker, renderLevel);
            *///?}
        }
        //?} elif >=26.1 {
        /*var deltaTracker = Minecraft.getInstance().getDeltaTracker();
        var profiler = McMinecraftClient.profiler();
        profiler.push("update");
        self.update(deltaTracker, renderLevel);
        profiler.popPush("extract");
        self.extract(deltaTracker, renderLevel);
        profiler.pop();
        self.render(deltaTracker, renderLevel);
        *///?} elif >=1.21.2 {
        /*self.render(Minecraft.getInstance().getDeltaTracker(), renderLevel);
        *///?} elif >=1.21 {
        /*self.render(Minecraft.getInstance().getTimer(), renderLevel);
        *///?} else {
        /*self.render(partialTicks, nanoTime, renderLevel);
        *///?}
    }

    public static void renderItemActivationAnimation(GameRenderer self, float partialTicks) {
        //? if >=26.3 {
        self.screenEffectRenderer.renderItemActivationAnimation(
                self.gameRenderState().levelRenderState.playerRenderState, new PoseStack(), partialTicks,
                McFeatureRenderDispatcher.collector());
        McFeatureRenderDispatcher.render();
        //?} elif >=1.21.9 {
        /*self.screenEffectRenderer.renderItemActivationAnimation(
                new PoseStack(), partialTicks, McFeatureRenderDispatcher.collector());
        McFeatureRenderDispatcher.render();
        *///?} elif >=1.21.6 {
        /*self.screenEffectRenderer.renderItemActivationAnimation(new PoseStack(), partialTicks);
        *///?} elif >=1.21 {
        /*Minecraft minecraft = Minecraft.getInstance();
        self.renderItemActivationAnimation(
                new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource()),
                partialTicks
        );
        *///?} else {
        /*self.renderItemActivationAnimation(0, 0, partialTicks);
        *///?}
    }
}
