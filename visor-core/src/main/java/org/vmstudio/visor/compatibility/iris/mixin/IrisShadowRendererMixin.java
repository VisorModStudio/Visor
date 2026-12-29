package org.vmstudio.visor.compatibility.iris.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.vmstudio.visor.compatibility.iris.IrisCompatHelper;

@Pseudo
@Mixin(targets = {
        "net.irisshaders.iris.shadows.ShadowRenderer",
        "net.coderbot.iris.pipeline.ShadowRenderer"
}, remap = false)
public class IrisShadowRendererMixin {
    //? if >=1.20.5 {
    @ModifyExpressionValue(method = "createShadowFrustum",
            at = @At(value = "INVOKE", target = "getGbufferProjection"))
    private Matrix4fc visor$includeRightEye(Matrix4fc projection) {
        return IrisCompatHelper.shadowCullProjection(projection);
    }
    //?} else {
    /*@ModifyExpressionValue(method = "createShadowFrustum",
            at = @At(value = "INVOKE", target = "getGbufferProjection"))
    private Matrix4f visor$includeRightEye(Matrix4f projection) {
        return IrisCompatHelper.shadowCullProjection(projection);
    }
    *///?}

    @ModifyExpressionValue(method = "createShadowFrustum",
            at = @At(value = "INVOKE",
                    target = "Lnet/irisshaders/iris/compat/dh/DHCompat;getProjection()Lorg/joml/Matrix4f;"),
            require = 0)
    private Matrix4f visor$includeRightEyeFar(Matrix4f projection) {
        return IrisCompatHelper.shadowCullProjection(projection);
    }
}
