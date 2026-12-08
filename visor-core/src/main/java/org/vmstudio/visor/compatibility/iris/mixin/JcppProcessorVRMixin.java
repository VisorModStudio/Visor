package org.vmstudio.visor.compatibility.iris.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.vmstudio.visor.compatibility.shaders.ShaderPatcher;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.api.client.settings.VRClientSettings;

@Pseudo
@Mixin(targets = {
        "net.irisshaders.iris.shaderpack.preprocessor.JcppProcessor",
        "net.coderbot.iris.shaderpack.preprocessor.JcppProcessor"
}, remap = false)
public class JcppProcessorVRMixin {
    @Unique
    private static final ThreadLocal<String> visor$lastPatched = new ThreadLocal<>();

    @ModifyVariable(method = "glslPreprocessSource*", at = @At("HEAD"), ordinal = 0, argsOnly = true, remap = false)
    private static String visor$patchShaderSource(String source) {
        if (source == null || source == visor$lastPatched.get() || !visor$shouldPatchForVr()) {
            return source;
        }
        String patched = ShaderPatcher.patchShader(source);
        visor$lastPatched.set(patched);
        return patched;
    }

    @Unique
    private static boolean visor$shouldPatchForVr() {
        return VisorState.get().isInitialized()
                || VRClientSettings.getVrPlayMode().canInitVR();
    }
}