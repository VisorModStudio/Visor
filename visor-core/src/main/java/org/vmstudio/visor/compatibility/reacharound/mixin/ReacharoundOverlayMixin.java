package org.vmstudio.visor.compatibility.reacharound.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vmstudio.visor.compatibility.MixinGate;
import org.vmstudio.visor.compatibility.reacharound.ReacharoundRenderCompat;

@Pseudo
@Mixin(targets = "com.spanser.reacharound.client.gui.Overlay", remap = false)
@MixinGate(classes = "com.spanser.reacharound.client.gui.Overlay")
public class ReacharoundOverlayMixin {
    @Unique
    private boolean visor$previewDrawn;

    @Inject(
            method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            require = 0,
            remap = false
    )
    private void visor$onPreviewDrawn(CallbackInfo ci) {
        visor$previewDrawn = true;
    }

    @Inject(method = "render", at = @At("RETURN"), require = 0, remap = false)
    private void visor$flushPreview(@Coerce Object context, CallbackInfo ci) {
        if (visor$previewDrawn) {
            visor$previewDrawn = false;
            ReacharoundRenderCompat.flushPreviewBuffer(context);
        }
    }
}
