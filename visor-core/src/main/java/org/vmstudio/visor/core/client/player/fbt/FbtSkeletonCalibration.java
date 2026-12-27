package org.vmstudio.visor.core.client.player.fbt;

import me.phoenixra.atumvr.api.input.body.skeleton.AtumVRBodySkeletonJoint;
import me.phoenixra.atumvr.api.input.body.skeleton.AtumVRBodySkeletonView;
import me.phoenixra.atumvr.api.misc.pose.AtumVRPose;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.core.client.player.fbt.FbtTrackerCalibration.Offset;

import java.util.EnumMap;
import java.util.Map;

/**
 * Solves and applies per-role calibration offsets for FBT skeleton mode.
 * <p>
 *     No user input is required: the runtime delivers the body skeleton in a T-pose,
 *     an auto-calibrated model of the user's body size. For each role, a rigid offset is
 *     solved so that the T-pose joint pose matches the same ideal body model
 *     used by the tracker calibration (see {@link FbtTrackerCalibration}). The offset
 *     is constant in joint-local space, so at runtime the calibrated pose is
 *     {@code M_live * M_off} (right-multiplied): in the T-pose, the joints land at the
 *     standardized positions at the user's current placement and facing,
 *     and walking and turning keep the joint centered inside the limb or torso.
 * </p>
 */
public final class FbtSkeletonCalibration {

    /** hips height as a fraction of the standing height in the runtime's T-pose skeleton */
    private static final float HIPS_HEIGHT_FRACTION = 0.527f;
    private static final float MIN_STATURE = 1.2f;
    private static final float MAX_STATURE = 2.2f;

    private static final Map<FbtTrackerRole, Offset> OFFSETS = new EnumMap<>(FbtTrackerRole.class);

    private static @Nullable AtumVRBodySkeletonView appliedSkeleton;
    private static int appliedVersion = -1;
    private static float appliedFullHeight = Float.NaN;

    private FbtSkeletonCalibration() {
    }

    /**
     * Solves the offsets for the current T-pose skeleton.
     * Called every frame in skeleton mode, work only happens when the T-pose (re)arrives.
     */
    public static void ensure(@NotNull AtumVRBodySkeletonView skeleton) {
        int version = skeleton.getTposeVersion();
        if (version == 0) {
            clearAll();
            return;
        }
        if (skeleton == appliedSkeleton
                && version == appliedVersion
                && VRClientSettings.getFullHeight() == appliedFullHeight) {
            return;
        }

        AtumVRPose root = skeleton.getTposeJointPose(AtumVRBodySkeletonJoint.ROOT);
        AtumVRPose hips = skeleton.getTposeJointPose(AtumVRBodySkeletonJoint.HIPS);
        AtumVRPose armUpperLeft = skeleton.getTposeJointPose(AtumVRBodySkeletonJoint.LEFT_ARM_UPPER);
        AtumVRPose armUpperRight = skeleton.getTposeJointPose(AtumVRBodySkeletonJoint.RIGHT_ARM_UPPER);
        if (root == null || hips == null || armUpperLeft == null || armUpperRight == null) {
            clearAndStamp(skeleton, version);
            return;
        }
        Vector3fc hipsPos = hips.position();
        Vector3fc rootPos = root.position();

        // body axes from the T-pose; the facing is derived from the left/right arms,
        // so it holds regardless of the direction the skeleton faces
        Vector3f right = new Vector3f(
                armUpperRight.position().x() - armUpperLeft.position().x(), 0.0f,
                armUpperRight.position().z() - armUpperLeft.position().z()
        );
        if (right.length() < 0.01f) {
            clearAndStamp(skeleton, version);
            return;
        }
        right.normalize();
        Vector3f facing = new Vector3f(0.0f, 1.0f, 0.0f).cross(right);
        Quaternionf idealRotation = new Quaternionf().rotationY(FbtTrackerCalibration.yawFromFacing(facing));

        // height from the skeleton's own stature (the hips above the root),
        // the stored measurement as fallback
        float H = (hipsPos.y() - rootPos.y()) / HIPS_HEIGHT_FRACTION;
        if (H < MIN_STATURE || H > MAX_STATURE) {
            H = (VRClientSettings.getFullHeight() + 0.10f) / FbtTrackerCalibration.EYE_HEIGHT_FRACTION;
        }

        // the root sits on the floor in the skeleton's model space
        float floorY = rootPos.y();
        // when the root is not on the floor, anchor the floor to the feet
        AtumVRPose footLeft = skeleton.getTposeJointPose(AtumVRBodySkeletonJoint.LEFT_FOOT_BALL);
        AtumVRPose footRight = skeleton.getTposeJointPose(AtumVRBodySkeletonJoint.RIGHT_FOOT_BALL);
        if (footLeft != null && footRight != null) {
            float footY = Math.min(footLeft.position().y(), footRight.position().y());
            if (footY < floorY) {
                floorY = footY - FbtTrackerCalibration.FOOT_Y * H;
            }
        }
        // when neither the root nor the feet can anchor the floor, use the hips
        if (hipsPos.y() - floorY < 0.2f * H) {
            floorY = hipsPos.y() - FbtTrackerCalibration.WAIST_Y * H;
        }

        // hand positions for the elbows: the T-pose palm, the wrist as fallback
        Vector3f palmLeft = handPosition(
                skeleton,
                AtumVRBodySkeletonJoint.LEFT_HAND_PALM,
                AtumVRBodySkeletonJoint.LEFT_HAND_WRIST
        );
        Vector3f palmRight = handPosition(
                skeleton,
                AtumVRBodySkeletonJoint.RIGHT_HAND_PALM,
                AtumVRBodySkeletonJoint.RIGHT_HAND_WRIST
        );

        OFFSETS.clear();
        for (FbtTrackerRole role : FbtTrackerRole.values()) {
            AtumVRPose tpose = skeleton.getTposeJointPose(role.getSkeletonJoint());
            if (tpose == null) {
                continue;
            }
            if ((role == FbtTrackerRole.LEFT_ELBOW && palmLeft == null)
                    || (role == FbtTrackerRole.RIGHT_ELBOW && palmRight == null)) {
                continue;
            }
            Vector3f ideal = FbtTrackerCalibration.idealPosition(role, palmLeft, palmRight,
                    H, floorY, hipsPos.x(), hipsPos.z(), facing, right);
            OFFSETS.put(role, FbtTrackerCalibration.solveOffset(
                    tpose.position(), tpose.orientation(), ideal, idealRotation
            ));
        }
        stamp(skeleton, version);
    }

    /**
     * Returns the solved offset for a role, or null when the role is unsolved
     * (for example a leg role without the full body joint set)
     */
    public static @Nullable Offset getOffset(@NotNull FbtTrackerRole role) {
        return OFFSETS.get(role);
    }

    private static void clearAll() {
        OFFSETS.clear();
        appliedSkeleton = null;
        appliedVersion = -1;
        appliedFullHeight = Float.NaN;
    }

    private static void clearAndStamp(@NotNull AtumVRBodySkeletonView skeleton, int version) {
        clearAll();
        stamp(skeleton, version);
    }

    private static void stamp(@NotNull AtumVRBodySkeletonView skeleton, int version) {
        appliedSkeleton = skeleton;
        appliedVersion = version;
        appliedFullHeight = VRClientSettings.getFullHeight();
    }

    private static @Nullable Vector3f handPosition(@NotNull AtumVRBodySkeletonView skeleton,
                                                   @NotNull AtumVRBodySkeletonJoint primary,
                                                   @NotNull AtumVRBodySkeletonJoint fallback) {
        AtumVRPose pose = skeleton.getTposeJointPose(primary);
        if (pose == null) {
            pose = skeleton.getTposeJointPose(fallback);
        }
        return pose == null ? null : new Vector3f(pose.position());
    }
}

