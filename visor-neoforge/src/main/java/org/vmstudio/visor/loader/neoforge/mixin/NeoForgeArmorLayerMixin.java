package org.vmstudio.visor.loader.neoforge.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vmstudio.visor.core.client.render.VRRenderState;

@Mixin(HumanoidArmorLayer.class)
public abstract class NeoForgeArmorLayerMixin {

    // NeoForge 1.21.1 draws armor through an overload of its own, past the core's hook
    //? if >=1.21 && <1.21.2 {
    /*@Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
            at = @At("HEAD"), remap = false, cancellable = true)
    private void visor$hideHeadArmorOnVRSelf(
            CallbackInfo ci,
            @Local(argsOnly = true) LivingEntity entity,
            @Local(argsOnly = true) EquipmentSlot slot)
    {
        if (slot == EquipmentSlot.HEAD && VRRenderState.isViewFromEyesOf(entity)) {
            ci.cancel();
        }
    }
    *///?}
}
