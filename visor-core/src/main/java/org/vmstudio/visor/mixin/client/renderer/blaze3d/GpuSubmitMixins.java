//? if >=26.2 {
package org.vmstudio.visor.mixin.client.renderer.blaze3d;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vmstudio.visor.core.client.VisorState;

import java.util.ArrayDeque;
import java.util.Queue;

public class GpuSubmitMixins {

    private static final int VANILLA_SUBMITS_IN_FLIGHT = 2;
    private static final int VR_SUBMITS_IN_FLIGHT = 10;

    @Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
    public abstract static class GlCommandEncoderMixin {

        @Shadow
        private long currentSubmitIndex;

        @Shadow
        public abstract boolean awaitSubmit(long index, long timeoutNS);

        @ModifyExpressionValue(method = "<init>", at = @At(value = "CONSTANT", args = "intValue=2"), require = 1)
        private int visor$moreFences(int original) {
            return VR_SUBMITS_IN_FLIGHT;
        }

        @ModifyExpressionValue(method = {"<init>", "currentSubmitSlot", "submit", "awaitSubmit"},
                at = @At(value = "CONSTANT", args = "longValue=2"), require = 5)
        private long visor$moreSubmitsInFlight(long original) {
            return VR_SUBMITS_IN_FLIGHT;
        }

        @Inject(method = "submit", at = @At("TAIL"), require = 1)
        private void visor$keepVanillaLimit(CallbackInfo ci) {
            if (VisorState.get().isNotActive()) {
                awaitSubmit(currentSubmitIndex - VANILLA_SUBMITS_IN_FLIGHT, Long.MAX_VALUE);
            }
        }
    }

    //? if >=26.3 {
    @Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlTransientMemory$PersistentMapping")
    //?} else {
    /*@Mixin(targets = "com.mojang.blaze3d.opengl.GlTransientMemory$PersistentMapping")
    *///?}
    public abstract static class PersistentMappingMixin {

        @ModifyExpressionValue(method = "<init>", at = @At(value = "CONSTANT", args = "intValue=2"), require = 1)
        private int visor$moreRotations(int original) {
            return VR_SUBMITS_IN_FLIGHT;
        }
    }

    //? if >=26.3 {
    @Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlTransientMemory$Fallback")
    //?} else {
    /*@Mixin(targets = "com.mojang.blaze3d.opengl.GlTransientMemory$Fallback")
    *///?}
    public abstract static class FallbackMixin {

        @Unique
        private final Queue<Runnable> visor$rotations = new ArrayDeque<>();

        @WrapOperation(method = "rotate", at = @At(value = "INVOKE", target = "Ljava/lang/Runnable;run()V"), require = 1)
        private void visor$reuseLater(Runnable rotation, Operation<Void> original) {
            visor$rotations.add(rotation);
            if (visor$rotations.size() > VR_SUBMITS_IN_FLIGHT) {
                original.call(visor$rotations.remove());
            }
        }
    }
}
//?}
