package org.vmstudio.visor.api.compatibility.multiversion.render.vertex;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [PoseStack]
 */
@Facade
public final class McPoseStack {
    private McPoseStack() {
    }

    public static void rotate(PoseStack self, Quaternionf rotation) {
        //? if >=26.3 {
        self.rotate(rotation);
        //?} else {
        /*self.mulPose(rotation);
        *///?}
    }

    public static void mulPose(PoseStack self, Matrix4f matrix) {
        //? if >=1.20.5 {
        self.mulPose(matrix);
        //?} else {
        /*self.mulPoseMatrix(matrix);
        *///?}
    }
}
