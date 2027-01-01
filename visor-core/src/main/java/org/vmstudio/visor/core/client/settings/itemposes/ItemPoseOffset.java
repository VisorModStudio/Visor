package org.vmstudio.visor.core.client.settings.itemposes;

import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.common.utils.VRMathUtils;

public record ItemPoseOffset(@NotNull Vector3fc position,
                             @NotNull Quaternionfc rotation,
                             float scale) {

    public static final ItemPoseOffset NONE = new ItemPoseOffset(new Vector3f(), new Quaternionf(), 1.0f);

    public static final float MIN_SCALE = 0.25f;
    public static final float MAX_SCALE = 4.0f;


    public @NotNull ItemPoseOffset forArm(@NotNull HumanoidArm arm) {
        if (arm == HumanoidArm.RIGHT) {
            return this;
        }
        return new ItemPoseOffset(
                VRMathUtils.mirrorHorizontally(position),
                VRMathUtils.mirrorHorizontally(rotation),
                scale
        );
    }

    public @NotNull ItemPoseOffset withScale(float newScale) {
        return new ItemPoseOffset(position, rotation, newScale);
    }

    public @NotNull Matrix4f toMatrix() {
        return new Matrix4f().translationRotateScale(position, rotation, scale);
    }
}
