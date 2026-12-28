//? if >=1.21.3 {
package org.vmstudio.visor.mixin.client.renderer.entity.player.layers;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.vmstudio.visor.core.client.render.VRRenderState;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import org.vmstudio.visor.core.client.render.player.VRPlayerRenderState;

@Mixin(HumanoidArmorLayer.class)
public class HumanoidArmorLayerMixin {

    // 1.21.4 renamed the armor fields of the render state to *Equipment
    //? if >=1.21.9 {
    @ModifyExpressionValue(
            method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;headEquipment:Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack visor$hideHeadArmorOnVRSelf(ItemStack headItem, @Local(argsOnly = true) HumanoidRenderState state) {
        return VRRenderState.isViewFromEyesOf(VRPlayerRenderState.playerOf(state)) ? ItemStack.EMPTY : headItem;
    }
    //?} elif >=1.21.4 {
    /*@ModifyExpressionValue(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;headEquipment:Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack visor$hideHeadArmorOnVRSelf(ItemStack headItem, @Local(argsOnly = true) HumanoidRenderState state) {
        return VRRenderState.isViewFromEyesOf(VRPlayerRenderState.playerOf(state)) ? ItemStack.EMPTY : headItem;
    }
    *///?} else {
    /*@ModifyExpressionValue(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;headItem:Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack visor$hideHeadArmorOnVRSelf(ItemStack headItem, @Local(argsOnly = true) HumanoidRenderState state) {
        return VRRenderState.isViewFromEyesOf(VRPlayerRenderState.playerOf(state)) ? ItemStack.EMPTY : headItem;
    }
    *///?}
}
//?}
