package org.vmstudio.visor.loader.neoforge.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
//? if <1.21 {
/*import net.minecraft.client.Camera;
import net.neoforged.neoforge.client.event.ViewportEvent;
*///?}


@Mixin(GameRenderer.class)
public class NeoForgeGameRendererMixin {

    //? if <1.21 {
    /*@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;setAnglesInternal(FF)V", remap = false),
            method = "renderLevel", require = 1)
    public void visor$keepVRAnglesInEyes(Camera camera, float yaw, float pitch, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original) {
        if (org.vmstudio.visor.core.client.render.VRRenderState.getPhase().isVanilla()
                || !org.vmstudio.visor.core.client.render.VRRenderState.getRenderPass().isEye()) {
            original.call(camera, yaw, pitch);
        }
    }

    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/client/event/ViewportEvent$ComputeCameraAngles;getRoll()F",
            remap = false),
            method = "renderLevel", require = 1)
    public float visor$dropEventRollInEyes(ViewportEvent.ComputeCameraAngles event, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Float> original) {
        if (org.vmstudio.visor.core.client.render.VRRenderState.getPhase().isVanilla()
                || !org.vmstudio.visor.core.client.render.VRRenderState.getRenderPass().isEye()) {
            return original.call(event);
        }
        return 0F;
    }
    *///?}
}
