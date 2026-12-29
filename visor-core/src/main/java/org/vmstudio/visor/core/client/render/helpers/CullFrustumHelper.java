package org.vmstudio.visor.core.client.render.helpers;

import me.phoenixra.atumvr.api.enums.EyeType;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.compatibility.sodium.SodiumHelper;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.render.VRRenderState;

public class CullFrustumHelper {
    private CullFrustumHelper() {
        throw new UnsupportedOperationException("This is an utility class and cannot be instantiated");
    }

    public static Matrix4f widenCullProjection(Matrix4f projection) {
        if (VisorState.get().isNotActive() || ClientContext.renderer == null) {
            return projection;
        }
        if (!SodiumHelper.isLoaded()) {
            return projection;
        }
        VRRenderPass renderPass = VRRenderState.getRenderPass();
        if (!renderPass.isEye()) {
            return projection;
        }
        Matrix4fc left = ClientContext.renderer.getEyeProjection(EyeType.LEFT);
        Matrix4fc right = ClientContext.renderer.getEyeProjection(EyeType.RIGHT);
        if (left == null || right == null) {
            return projection;
        }
        return widen(projection, left, right);
    }

    public static Matrix4f widenToBothEyes(Matrix4fc leftProjection) {
        Matrix4f headView = ClientContext.localPlayer.getPoseData(PlayerPoseType.RENDER)
                .getHmd().getRotation().transpose(new Matrix4f());
        Matrix4f leftToHead = headView.mul(
                RenderPoseHelper.getViewRotation(VRRenderPass.EYE_LEFT).transpose(), new Matrix4f());
        Matrix4f rightToHead = headView.mul(
                RenderPoseHelper.getViewRotation(VRRenderPass.EYE_RIGHT).transpose(), new Matrix4f());
        return widen(
                leftProjection,
                turn(ClientContext.renderer.getEyeProjection(EyeType.LEFT), leftToHead),
                turn(ClientContext.renderer.getEyeProjection(EyeType.RIGHT), rightToHead)
        ).mul(leftToHead);
    }

    private static Matrix4f turn(Matrix4fc projection, Matrix4fc rotation) {
        Vector3f min = new Vector3f(Float.POSITIVE_INFINITY);
        Vector3f max = new Vector3f(Float.NEGATIVE_INFINITY);
        Vector3f corner = new Vector3f();
        for (int i = 0; i < 4; i++) {
            rotation.transformDirection(corner.set(
                    i % 2 == 0 ? tanLeft(projection) : tanRight(projection),
                    i < 2 ? tanDown(projection) : tanUp(projection),
                    -1.0f
            ));
            corner.div(Math.max(-corner.z, 0.001f));
            min.min(corner);
            max.max(corner);
        }
        return withTangents(projection, min.x, max.x, min.y, max.y);
    }

    private static Matrix4f widen(Matrix4fc projection, Matrix4fc left, Matrix4fc right) {
        float tanLeft = Math.min(tanLeft(projection), Math.min(tanLeft(left), tanLeft(right)));
        float tanRight = Math.max(tanRight(projection), Math.max(tanRight(left), tanRight(right)));
        float tanDown = Math.min(tanDown(projection), Math.min(tanDown(left), tanDown(right)));
        float tanUp = Math.max(tanUp(projection), Math.max(tanUp(left), tanUp(right)));

        double cullFovMargin = Math.toRadians(5);
        tanLeft = expand(tanLeft, -cullFovMargin);
        tanRight = expand(tanRight, cullFovMargin);
        tanDown = expand(tanDown, -cullFovMargin);
        tanUp = expand(tanUp, cullFovMargin);

        if (!(tanRight > tanLeft) || !(tanUp > tanDown)) {
            return new Matrix4f(projection);
        }
        return withTangents(projection, tanLeft, tanRight, tanDown, tanUp);
    }

    private static Matrix4f withTangents(Matrix4fc projection,
                                         float tanLeft, float tanRight, float tanDown, float tanUp) {
        Matrix4f result = new Matrix4f(projection);
        result.m00(2.0f / (tanRight - tanLeft));
        result.m11(2.0f / (tanUp - tanDown));
        result.m20((tanRight + tanLeft) / (tanRight - tanLeft));
        result.m21((tanUp + tanDown) / (tanUp - tanDown));
        return result;
    }

    private static float expand(float tangent, double marginRadians) {
        double angle = Math.atan(tangent) + marginRadians;
        double maxHalfAngle = Math.toRadians(85);
        angle = Math.max(-maxHalfAngle, Math.min(maxHalfAngle, angle));
        return (float) Math.tan(angle);
    }

    private static float tanLeft(Matrix4fc projection) {
        return (projection.m20() - 1.0f) / projection.m00();
    }

    private static float tanRight(Matrix4fc projection) {
        return (projection.m20() + 1.0f) / projection.m00();
    }

    private static float tanDown(Matrix4fc projection) {
        return (projection.m21() - 1.0f) / projection.m11();
    }

    private static float tanUp(Matrix4fc projection) {
        return (projection.m21() + 1.0f) / projection.m11();
    }
}
