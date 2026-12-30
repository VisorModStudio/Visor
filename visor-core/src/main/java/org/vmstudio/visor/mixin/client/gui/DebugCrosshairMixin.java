package org.vmstudio.visor.mixin.client.gui;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vmstudio.visor.core.client.VisorState;

//? if >=26.2 {
@Mixin(net.minecraft.client.renderer.DebugCrosshairRenderer.class)
//?} else {
/*@Mixin(net.minecraft.client.gui.components.DebugScreenOverlay.class)
*///?}
public class DebugCrosshairMixin {

    // before 1.21.6 it is in GuiMixin
    //? if >=1.21.6 {
    //? if >=26.2 {
    @Inject(at = @At("HEAD"), method = "render", cancellable = true)
    //?} else {
    /*@Inject(at = @At("HEAD"), method = "render3dCrosshair", cancellable = true)
    *///?}
    private void visor$noHeadLockedCrosshair(CallbackInfo ci) {
        if (VisorState.get().isActive()) {
            ci.cancel();
        }
    }
    //?}
}
