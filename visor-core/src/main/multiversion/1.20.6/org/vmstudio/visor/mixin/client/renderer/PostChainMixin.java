//? if >=1.20.6 <=1.21.1 {
/*package org.vmstudio.visor.mixin.client.renderer;

import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Mixin;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.render.VRRenderState;
import org.vmstudio.visor.core.client.render.target.MultiCameraRenderTarget;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.util.EnumMap;
import net.minecraft.server.packs.resources.ResourceProvider;


@Mixin(PostChain.class)
public class PostChainMixin {

    @Shadow
    @Final
    private RenderTarget screenTarget;

    @Unique @Final
    private final EnumMap<VRRenderPass, PostChain> visor$vrPostChains = new EnumMap<>(VRRenderPass.class);

    @Inject(method = "<init>", at = @At(value = "TAIL"))
    private void visor$onInit(TextureManager textureManager,
                              ResourceProvider resourceProvider,
                              RenderTarget screenTarget,
                              ResourceLocation name,
                              CallbackInfo ci) throws IOException, JsonSyntaxException {

        if (VisorState.get().isNotInitialized()
                || this.screenTarget != VRRenderState.getVanillaTarget()){
            return;
        }
        for (VRRenderPass renderPass : VRRenderPass.values()) {
            if(renderPass.isNull()) continue;

            var target = VRRenderState.getTargetForPass(renderPass);
            if(target == null) continue;
            visor$vrPostChains.put(renderPass,
                    new PostChain(
                            textureManager,
                            resourceProvider,
                            target,
                            name
                    )
            );
        }
    }

    @Inject(method = "process", at = @At(value = "HEAD"), cancellable = true)
    private void visor$processVRChains(float partialTicks, CallbackInfo ci) {
        if(VRRenderState.getPhase().isNotVRWorld()){
            return;
        }
        PostChain vrChain = this.visor$vrPostChains.get(VRRenderState.getRenderPass());
        if(vrChain == null){
            return;
        }
        vrChain.process(partialTicks);
        ci.cancel();
    }


    @Inject(method = "getTempTarget", at = @At("RETURN"), cancellable = true)
    private void visor$onGetTempTarget(String attributeName, CallbackInfoReturnable<RenderTarget> cir) {
        if (VisorState.get().isNotInitialized()
                || visor$vrPostChains.isEmpty()) {
            return;
        }
        var vrTempTargets = new EnumMap<VRRenderPass, RenderTarget>(VRRenderPass.class);
        visor$vrPostChains.forEach((d, pc) -> {
            vrTempTargets.put(d, pc.getTempTarget(attributeName));
        });
        cir.setReturnValue(
                new MultiCameraRenderTarget(
                        cir.getReturnValue(), vrTempTargets
                )
        );
    }


    // close() overrides AutoCloseable, so it carries the same name in every namespace
    @Inject(method = "close", at = @At("TAIL"), remap = false)
    private void visor$onClose(CallbackInfo ci) {
        visor$vrPostChains.values().forEach(PostChain::close);
        visor$vrPostChains.clear();
    }

    @Inject(method = "resize", at = @At("TAIL"))
    private void visor$onResize(CallbackInfo ci) {
        visor$vrPostChains.forEach((renderPass, pc) -> {
            RenderTarget target = VRRenderState.getTargetForPass(renderPass);
            if(target == null){
                return;
            }
            pc.resize(target.width, target.height);
        });
    }

}
*///?}
