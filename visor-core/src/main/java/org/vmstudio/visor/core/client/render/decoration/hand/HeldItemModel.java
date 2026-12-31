package org.vmstudio.visor.core.client.render.decoration.hand;

import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;


record HeldItemModel(boolean flatSprite,
                     @NotNull Vector3fc front,
                     @NotNull Vector3fc tip,
                     @NotNull Vector3fc size) {
    private static final float SPRITE_THICKNESS = 0.07f;

    static @NotNull HeldItemModel measure(@NotNull Matrix4fc handTransform,
                                          @NotNull List<? extends Vector3fc> corners) {
        Vector3f min = new Vector3f(Float.POSITIVE_INFINITY);
        Vector3f max = new Vector3f(Float.NEGATIVE_INFINITY);
        float minDepth = Float.POSITIVE_INFINITY;
        float maxDepth = Float.NEGATIVE_INFINITY;
        for (Vector3fc corner : corners) {
            minDepth = Math.min(minDepth, corner.z());
            maxDepth = Math.max(maxDepth, corner.z());
            Vector3f inHand = handTransform.transformPosition(corner, new Vector3f());
            min.min(inHand);
            max.max(inHand);
        }

        boolean flatSprite = !corners.isEmpty() && maxDepth - minDepth < SPRITE_THICKNESS;
        return new HeldItemModel(
                flatSprite,
                handTransform.transformDirection(0, 0, 1, new Vector3f()).normalize(),
                handTransform.transformDirection(flatSprite ? 1 : 0, 1, 0, new Vector3f()).normalize(),
                corners.isEmpty() ? new Vector3f() : max.sub(min)
        );
    }

    boolean isSpriteFacingAlongArm() {
        return flatSprite && Math.abs(front.z()) > 0.8f;
    }

    boolean isStandingInFist() {
        return size.y() > (flatSprite ? 0.5f : 1.5f) * size.z();
    }
}
