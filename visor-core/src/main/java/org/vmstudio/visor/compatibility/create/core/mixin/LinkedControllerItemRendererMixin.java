package org.vmstudio.visor.compatibility.create.core.mixin;

import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.vmstudio.visor.compatibility.MixinGate;
import org.vmstudio.visor.core.client.VisorState;

@Mixin(targets = "com.simibubi.create.content.redstone.link.controller.LinkedControllerItemRenderer", remap = false)
@MixinGate(classes = "com.simibubi.create.content.redstone.link.controller.LinkedControllerItemRenderer")
@Pseudo
public class LinkedControllerItemRendererMixin {

    @ModifyVariable(method = "renderNormal", at = @At("HEAD"), argsOnly = true)
    private static ItemDisplayContext visor$guiContextInHand(ItemDisplayContext transformType) {
        if (VisorState.get().isActive()) {
            if (transformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                    || transformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
                return ItemDisplayContext.GUI;
            }
        }
        return transformType;
    }
}
