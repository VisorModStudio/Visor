//? if >=1.20.1 <=1.21.1 {
/*package org.vmstudio.visor.mixin.client.renderer.entity.player.layers;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.render.VRRenderState;
import net.minecraft.world.item.ItemStack;

@Mixin(value = PlayerItemInHandLayer.class, priority = 900)
public class PlayerItemInHandLayerMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void visor$noItemInGui(
            CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) HumanoidArm arm)
    {
        if (visor$hideItem(entity, arm)) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getUseItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack visor$noSpyglass(
        ItemStack useItem, @Local(argsOnly = true) LivingEntity entity)
    {
        return VRRenderState.isSelfModelHandsRender(entity) ? ItemStack.EMPTY : useItem;
    }

    @Unique
    private static boolean visor$hideItem(@Nullable LivingEntity entity, HumanoidArm arm) {
        if (entity == null) {
            return false;
        }
        if (VRRenderState.isSpectatedVRView(entity)) {
            return true;
        }
        if (VRRenderState.isSelfModelRender(entity)) {
            if (!VRRenderState.isSelfModelHandsRender(entity)) {
                return true;
            }
            boolean leftHanded = ClientContext.localPlayer.isLeftHanded();
            return !ClientContext.decorationRenderer
                    .getHandState(HandType.fromMcArm(arm, leftHanded)).isWithItem();
        }
        return false;
    }
}
*///?}
