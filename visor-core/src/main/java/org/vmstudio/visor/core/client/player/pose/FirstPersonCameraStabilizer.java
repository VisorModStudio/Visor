package org.vmstudio.visor.core.client.player.pose;

import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.common.utils.VRMathUtils;


public class FirstPersonCameraStabilizer {
    private static final float POSITION_TIME_FACTOR = 0.5F;

    private static final float MAX_FRAME_GAP_SECONDS = 0.25F;
    private static final float MAX_POSITION_JUMP = 0.5F;
    private static final float MAX_ROTATION_JUMP_HALF_COS = (float) Math.cos(Math.toRadians(60.0) / 2.0);

    private static final float LEVEL_FULL_COS = (float) Math.cos(Math.toRadians(70.0));
    private static final float LEVEL_NONE_COS = (float) Math.cos(Math.toRadians(85.0));

    private final Quaternionf rotationStage = new Quaternionf();
    private final Quaternionf rotationSmooth = new Quaternionf();
    private final Vector3f positionStage = new Vector3f();
    private final Vector3f positionSmooth = new Vector3f();

    private final Quaternionf lastRawRotation = new Quaternionf();
    private final Vector3f lastRawPosition = new Vector3f();
    private long lastNanos;
    private boolean started;

    private final Matrix4f rotation = new Matrix4f();
    private final Vector3f position = new Vector3f();
    private final Vector3f direction = new Vector3f(VRMathUtils.FORWARD_VECTOR);


    public void update(@NotNull Matrix4fc rawRotation,
                       @NotNull Vector3fc rawPosition,
                       float smoothSeconds,
                       boolean levelHorizon,
                       long nanos) {
        if (smoothSeconds <= 0F && !levelHorizon) {
            started = false;
            rotation.set(rawRotation);
            position.set(rawPosition);
            rawRotation.transformDirection(VRMathUtils.FORWARD_VECTOR, direction);
            return;
        }

        Quaternionf raw = rawRotation.getNormalizedRotation(new Quaternionf());
        float deltaTime = (nanos - lastNanos) / 1.0E9F;
        lastNanos = nanos;

        if (!started
                || smoothSeconds <= 0F
                || deltaTime > MAX_FRAME_GAP_SECONDS
                || jumped(raw, rawPosition)) {
            rotationStage.set(raw);
            rotationSmooth.set(raw);
            positionStage.set(rawPosition);
            positionSmooth.set(rawPosition);
            started = true;
        } else if (deltaTime > 0F) {
            Quaternionf rotationStageBefore = new Quaternionf(rotationStage);
            Vector3f positionStageBefore = new Vector3f(positionStage);

            float rotationTime = smoothSeconds / 2F;
            follow(rotationStage, lastRawRotation, raw, deltaTime, rotationTime);
            follow(rotationSmooth, rotationStageBefore, rotationStage, deltaTime, rotationTime);

            float positionTime = smoothSeconds * POSITION_TIME_FACTOR / 2F;
            follow(positionStage, lastRawPosition, rawPosition, deltaTime, positionTime);
            follow(positionSmooth, positionStageBefore, positionStage, deltaTime, positionTime);
        }
        lastRawRotation.set(raw);
        lastRawPosition.set(rawPosition);

        Quaternionf camera = new Quaternionf(rotationSmooth);
        if (levelHorizon) {
            level(camera);
        }
        rotation.rotation(camera);
        position.set(positionSmooth);
        camera.transform(VRMathUtils.FORWARD_VECTOR, direction);
    }

    @NotNull
    public Matrix4fc getRotation() {
        return rotation;
    }

    @NotNull
    public Vector3fc getPosition() {
        return position;
    }

    @NotNull
    public Vector3fc getDirection() {
        return direction;
    }

    private boolean jumped(Quaternionf raw, Vector3fc rawPosition) {
        return rawPosition.distanceSquared(lastRawPosition) > MAX_POSITION_JUMP * MAX_POSITION_JUMP
                || Math.abs(raw.dot(lastRawRotation)) < MAX_ROTATION_JUMP_HALF_COS;
    }

    private void follow(Quaternionf state, Quaternionfc from, Quaternionfc to, float dt, float timeConstant) {
        Quaternionf input = new Quaternionf(from).slerp(to, inputPoint(dt, timeConstant));
        state.slerp(input, followShare(dt, timeConstant)).normalize();
    }

    private void follow(Vector3f state, Vector3fc from, Vector3fc to, float dt, float timeConstant) {
        Vector3f input = new Vector3f(from).lerp(to, inputPoint(dt, timeConstant));
        state.lerp(input, followShare(dt, timeConstant));
    }

    private float followShare(float dt, float timeConstant) {
        return (float) -Math.expm1(-dt / timeConstant);
    }

    private float inputPoint(float dt, float timeConstant) {
        double steps = (double) dt / timeConstant;
        double share = -Math.expm1(-steps);
        return (float) ((1.0 - share / steps) / share);
    }

    private void level(Quaternionf camera) {
        Vector3f right = camera.transform(VRMathUtils.RIGHT_VECTOR, new Vector3f());
        Vector3f up = camera.transform(VRMathUtils.UP_VECTOR, new Vector3f());

        float upright = (float) Math.sqrt(right.y * right.y + up.y * up.y);
        float weight = smoothstep(LEVEL_NONE_COS, LEVEL_FULL_COS, upright);
        if (weight > 0F) {
            camera.rotateZ((float) Math.atan2(-right.y, up.y) * weight);
        }
    }

    private float smoothstep(float edge0, float edge1, float x) {
        float t = Math.max(0F, Math.min(1F, (x - edge0) / (edge1 - edge0)));
        return t * t * (3F - 2F * t);
    }
}
