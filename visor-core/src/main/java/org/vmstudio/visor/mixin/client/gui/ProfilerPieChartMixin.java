package org.vmstudio.visor.mixin.client.gui;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.VROverlayDebugPanel;

//? if >=1.21.2 {
@Mixin(net.minecraft.client.gui.components.debugchart.ProfilerPieChart.class)
//?} else {
/*@Mixin(net.minecraft.client.gui.components.DebugScreenOverlay.class)
*///?}
public class ProfilerPieChartMixin {

    //? if >=1.21.2 {
    //? if >=26.1 {
    @Inject(at = @At("HEAD"), method = "extractRenderState", cancellable = true)
    //?} else {
    /*@Inject(at = @At("HEAD"), method = "render", cancellable = true)
    *///?}
    private void visor$cancelWhenOnDebugPanel(CallbackInfo ci) {
        if (VROverlayScreen.getRenderingOverlay() instanceof VROverlayDebugPanel) {
            ci.cancel();
        }
    }
    //?}
}
