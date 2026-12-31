package org.vmstudio.visor.mixin.client.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McDebugScreen;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages.DebugPageF3;

import java.util.List;

// before mods that draw their own F3 here
@Mixin(value = DebugScreenOverlay.class, priority = 999)
public class DebugScreenOverlayMixin {

    //? if >=26.1 {
    @Inject(at = @At("HEAD"), method = "extractRenderState", cancellable = true)
    //?} else {
    /*@Inject(at = @At("HEAD"), method = "render", cancellable = true)
    *///?}
    private void visor$onlyOnDebugPanel(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (VisorState.get().isActive()
                && McDebugScreen.isOpen()
                && VROverlayScreen.getRenderingOverlay() == null) {
            ci.cancel();
        }
    }

    // not reached if another mod draws these lines itself
    //? if >=26.1 {
    @Inject(at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0), method = "extractLines", cancellable = true)
    //?} else {
    /*@Inject(at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 0), method = "renderLines", cancellable = true)
    *///?}
    private void visor$linesToDebugPanel(CallbackInfo ci,
                                         @Local(argsOnly = true) List<String> lines,
                                         @Local(argsOnly = true) boolean left) {
        if (DebugPageF3.takeLines(lines, left)) {
            ci.cancel();
        }
    }

    // vanilla sizes this text by the desktop window
    //? if >=26.3 {
    @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"), method = "extractRenderState")
    private Object visor$textAsLargeAsGui(OptionInstance<Integer> instance, Operation<Object> original) {
        return VisorState.get().isActive() ? Integer.valueOf(-1) : original.call(instance);
    }
    //?}
}
