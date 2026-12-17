package org.vmstudio.visor.core.client.player.fbt;

import me.phoenixra.atumvr.api.misc.pose.AtumVRPose;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import org.joml.Vector3f;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.common.utils.VRMathUtils;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Stores and applies per-tracker calibration offsets for FBT tracker mode.
 * <p>
 *     The user stands in a T-pose and the current tracker poses are sampled. For each role,
 *     a rigid offset is solved so that the sampled pose matches an ideal body model built
 *     from the user's height and armspan (the elbow positions come from the controller poses). The offset
 *     is constant in tracker-local space (the strap is rigidly attached to the body part),
 *     so at runtime the calibrated pose is {@code M_raw * M_off} (right-multiplied):
 *     walking and turning keep the joint centered inside the limb or torso.
 * </p>
 */
public final class FbtTrackerCalibration {

    /**
     * Standard human proportions, as fractions of standing crown height H
     * (y values are measured from the floor, x/z from the spine centerline).
     */
    static final float EYE_HEIGHT_FRACTION = 0.936f;
    private static final float HMD_BEHIND_SPINE = 0.09f;
    private static final float SHOULDER_X = 0.115f;
    private static final float LEG_X = 0.06f;
    private static final float FOOT_FORWARD = 0.07f;

    static final float WAIST_Y = 0.53f;
    private static final float CHEST_Y = 0.73f;
    private static final float ELBOW_Y = 0.82f;
    private static final float KNEE_Y = 0.285f;
    private static final float ANKLE_Y = 0.045f;
    static final float FOOT_Y = 0.025f;

    /** the elbow sits this fraction of the way down the shoulder→hand line (the forearm is longer than the upper arm) */
    private static final float ELBOW_ARM_FRACTION = 0.45f;


    private FbtTrackerCalibration() {
    }

    /**
     * A solved tracker-local rigid offset.
     */
    public static final class Offset {
        private final Matrix4f matrix = new Matrix4f();
        private final Vector3f translation = new Vector3f();
        private final Quaternionf rotation = new Quaternionf();

        public Offset(@NotNull Vector3f translation, @NotNull Quaternionf rotation) {
            this.translation.set(translation);
            this.rotation.set(rotation).normalize();
            this.matrix.set(this.rotation)
                    .setTranslation(this.translation.x, this.translation.y, this.translation.z);
        }

        /**
         * Writes {@code out = M_raw * M_off}.
         */
        public void applyTo(@NotNull AtumVRPose rawPose, @NotNull Matrix4f out) {
            out.set(rawPose.matrix());
            out.mul(matrix);
        }
    }

    /**
     * Accumulator for pose samples, with hemisphere-aligned quaternion averaging.
     */
    public static final class Sample {
        private final Vector3f positionSum = new Vector3f();
        private final Quaternionf rotationSum = new Quaternionf();
        private int count;

        public void add(@NotNull Vector3fc position, @NotNull Quaternionfc rotation) {
            if (count == 0) {
                positionSum.set(position);
                rotationSum.set(rotation);
                count++;
                return;
            }
            positionSum.add(position);
            float rotationDot = rotationSum.x() * rotation.x() + rotationSum.y() * rotation.y()
                    + rotationSum.z() * rotation.z() + rotationSum.w() * rotation.w();
            if (rotationDot < 0.0f) {
                rotationSum.add(-rotation.x(), -rotation.y(), -rotation.z(), -rotation.w());
            } else {
                rotationSum.add(rotation.x(), rotation.y(), rotation.z(), rotation.w());
            }
            count++;
        }

        public void reset() {
            positionSum.zero();
            rotationSum.set(0f, 0f, 0f, 0f);
            count = 0;
        }

        public boolean isEmpty() {
            return count == 0;
        }

        public Vector3f averagePosition(@NotNull Vector3f out) {
            return out.set(positionSum).div(count);
        }

        public Quaternionf averageRotation(@NotNull Quaternionf out) {
            if (rotationSum.lengthSquared() < 1e-8f) {
                return out.identity();
            }
            return out.set(rotationSum).normalize();
        }
    }

    private static final class CacheEntry {
        private final String str;
        @Nullable
        private final Offset offset;

        private CacheEntry(@NotNull String str, @Nullable Offset offset) {
            this.str = str;
            this.offset = offset;
        }
    }

    //parsed offsets keyed on the raw config string; a changed string (save, clear, config reload) re-parses
    private static final Map<FbtTrackerRole, CacheEntry> CACHE = new EnumMap<>(FbtTrackerRole.class);

    /**
     * Returns the parsed offset for a role, or null when the role is uncalibrated or the stored value is malformed.
     */
    public static @Nullable Offset getOffset(@NotNull FbtTrackerRole role) {
        String str = getString(role);
        CacheEntry cached = CACHE.get(role);
        if (cached != null && cached.str.equals(str)) {
            return cached.offset;
        }
        Offset offset = parse(str);
        CACHE.put(role, new CacheEntry(str, offset));
        return offset;
    }

    public static boolean isCalibrated(@NotNull FbtTrackerRole role) {
        return !getString(role).isEmpty();
    }

    public static boolean hasAnyCalibration() {
        for (FbtTrackerRole role : FbtTrackerRole.values()) {
            if (!getString(role).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Saves a solved offset for a role.
     */
    public static void saveOffset(@NotNull FbtTrackerRole role,
                                  @NotNull Vector3f translation,
                                  @NotNull Quaternionf rotation) {
        setString(role, String.format(Locale.ROOT,
                "%.5f,%.5f,%.5f,%.5f,%.5f,%.5f,%.5f",
                translation.x, translation.y, translation.z,
                rotation.x, rotation.y, rotation.z, rotation.w));
    }

    public static void clearAll() {
        for (FbtTrackerRole role : FbtTrackerRole.values()) {
            setString(role, "");
        }
    }

    /**
     * Solves and stores offsets for every role that has samples.
     *
     * @param roleSamples per-role tracker pose samples from the T-pose
     * @param hmdSample   HMD pose sample from the T-pose (used for floor, facing and scale)
     * @param ctrlLeft    left controller sample, may be null
     * @param ctrlRight   right controller sample, may be null
     * @return the number of roles calibrated, or -1 when the HMD was not sampled
     */
    public static int calibrate(@NotNull EnumMap<FbtTrackerRole, Sample> roleSamples,
                                @NotNull Sample hmdSample,
                                @Nullable Sample ctrlLeft,
                                @Nullable Sample ctrlRight) {
        if (hmdSample.isEmpty()) {
            return -1;
        }

        Vector3f head = hmdSample.averagePosition(new Vector3f());
        Quaternionf headRot = hmdSample.averageRotation(new Quaternionf());

        // eye height: the standing head y in the floor-anchored space;
        // fall back to the stored measurement (pivot-based, 10 cm below the eyes) plus that offset
        float eyeHeight = head.y >= VRClientSettings.MIN_HEIGHT
                ? head.y
                : VRClientSettings.getFullHeight() + 0.10f;
        float H = eyeHeight / EYE_HEIGHT_FRACTION;
        float floorY = head.y - eyeHeight;

        // yaw-only facing: project the HMD forward onto the XZ plane so head tilt can't tilt the body
        Vector3f facing = headRot.transform(new Vector3f(VRMathUtils.FORWARD_VECTOR));
        facing.y = 0.0f;
        if (facing.length() < 0.01f) {
            facing.set(VRMathUtils.FORWARD_VECTOR);
        } else {
            facing.normalize();
        }
        Quaternionf idealRotation = new Quaternionf().rotationY(yawFromFacing(facing));
        Vector3f right = new Vector3f(facing).cross(new Vector3f(0.0f, 1.0f, 0.0f));
        float spineX = head.x - facing.x * HMD_BEHIND_SPINE;
        float spineZ = head.z - facing.z * HMD_BEHIND_SPINE;

        // elbow positions: derived from the controllers in the T-pose
        Vector3f ctrlL = ctrlLeft != null && !ctrlLeft.isEmpty() ? ctrlLeft.averagePosition(new Vector3f()) : null;
        Vector3f ctrlR = ctrlRight != null && !ctrlRight.isEmpty() ? ctrlRight.averagePosition(new Vector3f()) : null;
        int calibrated = 0;
        for (FbtTrackerRole role : FbtTrackerRole.values()) {
            Sample sample = roleSamples.get(role);
            if (sample == null || sample.isEmpty()) {
                continue;
            }

            if ((role == FbtTrackerRole.LEFT_ELBOW && ctrlL == null) || (role == FbtTrackerRole.RIGHT_ELBOW && ctrlR == null)) {
                continue;
            }

            Vector3f ideal = idealPosition(role, ctrlL, ctrlR,
                    H, floorY, spineX, spineZ, facing, right);
            Offset offset = solveOffset(sample.averagePosition(new Vector3f()),
                    sample.averageRotation(new Quaternionf()),
                    ideal, idealRotation);
            saveOffset(role, offset.translation, offset.rotation);
            calibrated++;
        }
        return calibrated;
    }

    /**
     * Yaw of a facing vector, matching the ideal model rotation convention
     */
    static float yawFromFacing(@NotNull Vector3fc facing) {
        return (float) Math.atan2(-facing.x(), -facing.z());
    }

    /**
     * Solves the constant sensor-local rigid offset
     * that maps the raw pose onto the ideal pose: {@code M_off = M_raw^-1 * M_ideal}
     */
    static @NotNull Offset solveOffset(@NotNull Vector3fc rawPos,
                                       @NotNull Quaternionfc rawRot,
                                       @NotNull Vector3fc idealPos,
                                       @NotNull Quaternionfc idealRot) {
        Quaternionf rawInv = new Quaternionf(rawRot).conjugate().normalize();
        Quaternionf rotationOffset = new Quaternionf(rawInv).mul(idealRot).normalize();
        Vector3f translationOffset = rawInv.transform(new Vector3f(idealPos).sub(rawPos));
        return new Offset(translationOffset, rotationOffset);
    }

    static @NotNull Vector3f idealPosition(@NotNull FbtTrackerRole role,
                                                   @Nullable Vector3f ctrlL,
                                                   @Nullable Vector3f ctrlR,
                                                   float H, float floorY,
                                                   float spineX, float spineZ,
                                                   @NotNull Vector3f facing,
                                                   @NotNull Vector3f right) {
        Vector3f out = new Vector3f(spineX, floorY, spineZ);
        switch (role) {
            case WAIST -> out.y = floorY + WAIST_Y * H;
            case CHEST -> out.y = floorY + CHEST_Y * H;
            case LEFT_ELBOW -> addElbow(out, -1.0f, ctrlL, H, floorY, spineX, spineZ, right);
            case RIGHT_ELBOW -> addElbow(out, 1.0f, ctrlR, H, floorY, spineX, spineZ, right);
            case LEFT_KNEE -> addLeg(out, -1.0f, KNEE_Y, H, floorY, right);
            case RIGHT_KNEE -> addLeg(out, 1.0f, KNEE_Y, H, floorY, right);
            case LEFT_ANKLE -> addLeg(out, -1.0f, ANKLE_Y, H, floorY, right);
            case RIGHT_ANKLE -> addLeg(out, 1.0f, ANKLE_Y, H, floorY, right);
            case LEFT_FOOT -> {
                addLeg(out, -1.0f, FOOT_Y, H, floorY, right);
                out.add(facing.x * FOOT_FORWARD * H, facing.y * FOOT_FORWARD * H, facing.z * FOOT_FORWARD * H);
            }
            case RIGHT_FOOT -> {
                addLeg(out, 1.0f, FOOT_Y, H, floorY, right);
                out.add(facing.x * FOOT_FORWARD * H, facing.y * FOOT_FORWARD * H, facing.z * FOOT_FORWARD * H);
            }
        }
        return out;
    }

    private static void addElbow(@NotNull Vector3f out, float side,
                                 @Nullable Vector3f controller,
                                 float H, float floorY,
                                 float spineX, float spineZ,
                                 @NotNull Vector3f right) {
        out.set(spineX + right.x * SHOULDER_X * H * side,
                floorY + ELBOW_Y * H,
                spineZ + right.z * SHOULDER_X * H * side);
        out.add((controller.x - out.x) * ELBOW_ARM_FRACTION,
                (controller.y - out.y) * ELBOW_ARM_FRACTION,
                (controller.z - out.z) * ELBOW_ARM_FRACTION);
    }

    private static void addLeg(@NotNull Vector3f out, float side, float yFraction,
                               float H, float floorY, @NotNull Vector3f right) {
        out.x += right.x * LEG_X * H * side;
        out.y = floorY + yFraction * H;
        out.z += right.z * LEG_X * H * side;
    }

    private static @Nullable Offset parse(@NotNull String str) {
        if (str.isEmpty()) {
            return null;
        }
        String[] parts = str.split(",");
        if (parts.length != 7) {
            return null;
        }
        try {
            Vector3f translation = new Vector3f(
                    Float.parseFloat(parts[0]),
                    Float.parseFloat(parts[1]),
                    Float.parseFloat(parts[2])
            );
            Quaternionf rotation = new Quaternionf(
                    Float.parseFloat(parts[3]),
                    Float.parseFloat(parts[4]),
                    Float.parseFloat(parts[5]),
                    Float.parseFloat(parts[6])
            );
            if (rotation.lengthSquared() < 1e-8f) {
                return null;
            }
            rotation.normalize();
            return new Offset(translation, rotation);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String getString(@NotNull FbtTrackerRole role) {
        String value = switch (role) {
            case WAIST -> VRClientSettings.getFbtTrackerOffsetWaist();
            case CHEST -> VRClientSettings.getFbtTrackerOffsetChest();
            case LEFT_ELBOW -> VRClientSettings.getFbtTrackerOffsetLeftElbow();
            case RIGHT_ELBOW -> VRClientSettings.getFbtTrackerOffsetRightElbow();
            case LEFT_KNEE -> VRClientSettings.getFbtTrackerOffsetLeftKnee();
            case RIGHT_KNEE -> VRClientSettings.getFbtTrackerOffsetRightKnee();
            case LEFT_ANKLE -> VRClientSettings.getFbtTrackerOffsetLeftAnkle();
            case RIGHT_ANKLE -> VRClientSettings.getFbtTrackerOffsetRightAnkle();
            case LEFT_FOOT -> VRClientSettings.getFbtTrackerOffsetLeftFoot();
            case RIGHT_FOOT -> VRClientSettings.getFbtTrackerOffsetRightFoot();
        };
        return value == null ? "" : value;
    }

    private static void setString(@NotNull FbtTrackerRole role, @NotNull String value) {
        switch (role) {
            case WAIST -> VRClientSettings.setFbtTrackerOffsetWaist(value);
            case CHEST -> VRClientSettings.setFbtTrackerOffsetChest(value);
            case LEFT_ELBOW -> VRClientSettings.setFbtTrackerOffsetLeftElbow(value);
            case RIGHT_ELBOW -> VRClientSettings.setFbtTrackerOffsetRightElbow(value);
            case LEFT_KNEE -> VRClientSettings.setFbtTrackerOffsetLeftKnee(value);
            case RIGHT_KNEE -> VRClientSettings.setFbtTrackerOffsetRightKnee(value);
            case LEFT_ANKLE -> VRClientSettings.setFbtTrackerOffsetLeftAnkle(value);
            case RIGHT_ANKLE -> VRClientSettings.setFbtTrackerOffsetRightAnkle(value);
            case LEFT_FOOT -> VRClientSettings.setFbtTrackerOffsetLeftFoot(value);
            case RIGHT_FOOT -> VRClientSettings.setFbtTrackerOffsetRightFoot(value);
        }
    }
}
