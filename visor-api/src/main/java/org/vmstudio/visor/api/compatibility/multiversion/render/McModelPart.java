package org.vmstudio.visor.api.compatibility.multiversion.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [ModelPart]
 */
@Facade
public final class McModelPart {
    private McModelPart() {
    }

    public static void render(ModelPart self,
                              PoseStack poseStack,
                              VertexConsumer consumer,
                              int packedLight,
                              int packedOverlay) {
        //? if >=1.21 {
        self.render(poseStack, consumer, packedLight, packedOverlay, 0xFFFFFFFF);
        //?} else {
        /*self.render(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        *///?}
    }
}
