package org.vmstudio.visor.api.client.gui.overlays;


import org.joml.Quaternionfc;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.gui.overlays.options.types.OverlayOptionsPose;
import org.vmstudio.visor.api.client.player.pose.PoseAnchor;
import org.vmstudio.visor.api.client.player.pose.VRPlayerPoseClient;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.common.player.VRPose;
import org.vmstudio.visor.api.common.utils.VRMathUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Helper class for overlays
 */
public class VROverlayHelper {

    private VROverlayHelper() {
        throw new UnsupportedOperationException("This is an utility class and cannot be instantiated");
    }

    /**
     * Quaternion-based variant of {@link #applyPose(VROverlay, PoseAnchor, PoseAnchor, float, boolean, Vector3fc, Vector3fc)}.
     * Prefer this when working with {@link OverlayOptionsPose}, whose rotation offset
     * is now stored as a quaternion to avoid gimbal lock during edits.
     */
    public static void applyPose(@NotNull VROverlay overlay,
                                 @NotNull PoseAnchor positionAnchor,
                                 @NotNull PoseAnchor rotationAnchor,
                                 float overlayScale,
                                 boolean aimRotation,
                                 @NotNull Vector3fc positionOffset,
                                 @NotNull Quaternionfc rotationOffset
    ) {
        if(isLeftHandMirrored(positionAnchor, rotationAnchor)){
            positionOffset = leftHandMirror(positionOffset);
            rotationOffset = leftHandMirror(rotationOffset);
        }

        VRPlayerPoseClient renderPose = VisorAPI.client().getVRLocalPlayer()
                .getPoseData(PlayerPoseType.RENDER);

        Vector3f newPosition = positionAnchor.anchorPos(
                renderPose,
                positionOffset
        );
        Matrix4f newRotation;
        if(aimRotation){
            newRotation = rotationAnchor.anchorRotationAim(
                    renderPose,
                    rotationOffset,
                    newPosition
            );
        } else {
            newRotation = rotationAnchor.anchorRotation(
                    renderPose,
                    rotationOffset
            );
        }
        overlay.getPose().update(
                newPosition,
                newRotation,
                overlayScale
        );
    }

    /**
     * Captures pose of origin as an offset for a specified target
     *
     * In practice, it applies a pose same as of origin but keeping anchors unchanged.
     *
     * @param origin The overlay to take the pose of
     * @param target The pose options to change
     */
    public static void capturePoseToOptions(@NotNull VROverlayPose origin,
                                            @NotNull OverlayOptionsPose target) {
        VRPlayerPoseClient renderPose = VisorAPI.client().getVRLocalPlayer()
                .getPoseData(PlayerPoseType.RENDER);
        boolean mirrored = isLeftHandMirrored(target.getPositionAnchor(), target.getRotationAnchor());

        VRPose positionAnchor = target.getPositionAnchor().getAnchor(renderPose);
        Vector3f positionOffset = positionAnchor.inverseTransformDirection(
                origin.getPosition().sub(positionAnchor.getPosition(), new Vector3f())
        ).div(renderPose.getWorldScale());
        target.setPositionOffset(mirrored ? leftHandMirror(positionOffset) : positionOffset);

        if(target.isAimedRotation()) return;

        VRPose rotationAnchor = target.getRotationAnchor().getAnchor(renderPose);
        Quaternionf rotationOffset = rotationAnchor.getRotation().invert(new Matrix4f())
                .mul(origin.getRotation())
                .getNormalizedRotation(new Quaternionf());
        target.setRotationOffset(mirrored ? leftHandMirror(rotationOffset) : rotationOffset);
    }

    /**
     * If pose of these anchors get mirrored for left-handed mode
     *
     *
     * @param positionAnchor The position anchor
     * @param rotationAnchor The rotation anchor
     * @return true/false
     */
    public static boolean isLeftHandMirrored(@NotNull PoseAnchor positionAnchor,
                                             @NotNull PoseAnchor rotationAnchor) {
        return VisorAPI.client().getVRLocalPlayer().isLeftHanded()
                && (isHand(positionAnchor) || isHand(rotationAnchor));
    }

    private static boolean isHand(PoseAnchor anchor) {
        return anchor == PoseAnchor.MAIN_HAND || anchor == PoseAnchor.OFFHAND;
    }

    static Vector3f leftHandMirror(Vector3fc offset) {
        return new Vector3f(-offset.x(), offset.y(), offset.z());
    }

    static Quaternionf leftHandMirror(Quaternionfc rotation) {
        return new Quaternionf(rotation.x(), -rotation.y(), -rotation.z(), rotation.w());
    }

    /**
     * Convenient if you want to use room relative pose
     * instead of render pose that uses world coordinates
     * @param overlay the overlay
     * @param overlayScale the new overlay scale
     * @param relativePosition the new position relative to room
     * @param relativeRotation the new rotation relative to room
     */
    public static void applyRelativePose(@NotNull VROverlay overlay,
                                         float overlayScale,
                                         @NotNull Vector3fc relativePosition,
                                         @NotNull Matrix4f relativeRotation){
        VRPlayerPoseClient renderPose = VisorAPI.client().getVRLocalPlayer()
                .getPoseData(PlayerPoseType.RENDER);

        Vector3f renderScreenPos = renderPose.convertPositionFrom(
                PlayerPoseType.ROOM,
                relativePosition
        );
        Matrix4f renderScreenRotation =  renderPose.convertRotationFrom(
                PlayerPoseType.ROOM,
                relativeRotation
        );

        overlay.getPose().update(
                renderScreenPos,
                renderScreenRotation,
                overlayScale
        );
    }

    /**
     * Apply new pose to an overlay with specified pose Anchors
     *
     * <p>You can also adjust offsets for position and rotation</p>
     *
     * <p>If <code>aimRotation</code> is true,
     * the overlay is aimed at rotation anchor.
     * Otherwise, applies same rotation as anchor<p/>
     *
     * <p>Offsets are meant for a right-handed player.
     * A left-handed one gets their mirror image, if any of the anchors is a hand</p>
     *
     * @param overlay        The overlay
     * @param positionAnchor   The position anchor
     * @param rotationAnchor   The rotation anchor
     * @param overlayScale   The scale of an overlay quad
     * @param aimRotation    If aim overlay at rotation anchor
     * @param positionOffset The position offset
     * @param rotationOffset The rotation offset
     */
    public static void applyPose(@NotNull VROverlay overlay,
                                 @NotNull PoseAnchor positionAnchor,
                                 @NotNull PoseAnchor rotationAnchor,
                                 float overlayScale,
                                 boolean aimRotation,
                                 @NotNull Vector3fc positionOffset,
                                 @NotNull Vector3fc rotationOffset
    ) {
        if(isLeftHandMirrored(positionAnchor, rotationAnchor)){
            positionOffset = leftHandMirror(positionOffset);
            rotationOffset = new Vector3f(rotationOffset.x(), -rotationOffset.y(), -rotationOffset.z());
        }

        VRPlayerPoseClient renderPose = VisorAPI.client().getVRLocalPlayer()
                .getPoseData(PlayerPoseType.RENDER);

        Vector3f newPosition = positionAnchor.anchorPos(
                renderPose,
                positionOffset
        );
        Matrix4f newRotation;
        if(aimRotation){
            newRotation = rotationAnchor.anchorRotationAim(
                    renderPose,
                    rotationOffset,
                    newPosition
            );
        } else {
            newRotation = rotationAnchor.anchorRotation(
                    renderPose,
                    rotationOffset
            );
        }
        overlay.getPose().update(
                newPosition,
                newRotation,
                overlayScale
        );
    }

    /**
     * Shorter version of {@link #applyPose(VROverlay, PoseAnchor, PoseAnchor, float, boolean, Vector3fc, Vector3fc)}
     *
     * @param overlay        The overlay
     * @param positionAnchor   The position anchor
     * @param rotationAnchor   The rotation anchor
     * @param overlayScale   The scale of an overlay quad
     * @param aimRotation    If aim overlay at rotation anchor
     */
    public static void applyPose(@NotNull VROverlay overlay,
                                 @NotNull PoseAnchor positionAnchor,
                                 @NotNull PoseAnchor rotationAnchor,
                                 float overlayScale,
                                 boolean aimRotation
    ){
        applyPose(
                overlay,
                positionAnchor,
                rotationAnchor,
                overlayScale,
                aimRotation,
                VRMathUtils.ZERO_VECTOR,
                VRMathUtils.ZERO_VECTOR
        );
    }

    /**
     * Anchors one overlay’s chosen point onto another overlay’s chosen point,
     * with optional positional and rotational offsets.
     *
     * @param targetOverlay the overlay to update
     * @param targetNormalX normalized X on the target quad(–1=left, +1=right)
     * @param targetNormalY normalized Y on the target quad(–1=bottom, +1=top)
     * @param targetUseCursorBounds whether to use the target’s cursor bounds
     * @param anchorOverlay the overlay to anchor to
     * @param anchorNormalX normalized X on the anchor quad(–1=left, +1=right)
     * @param anchorNormalY normalized Y on the anchor quad(–1=bottom, +1=top)
     * @param anchorUseCursorBounds whether to use the anchor’s cursor bounds
     * @param positionOffset extra translation in anchor’s local axes
     * @param rotationOffset extra Euler‐angle rotation after anchoring
     */
    public static void anchorWithOverlay(@NotNull VROverlay targetOverlay,
                                         float  targetNormalX,
                                         float  targetNormalY,
                                         boolean targetUseCursorBounds,
                                         @NotNull VROverlay anchorOverlay,
                                         float  anchorNormalX,
                                         float  anchorNormalY,
                                         boolean anchorUseCursorBounds,
                                         @NotNull Vector3fc positionOffset,
                                         @NotNull Vector3fc rotationOffset) {
        VROverlayPose targetPose = targetOverlay.getPose();
        VROverlayPose anchorPose = anchorOverlay.getPose();
        VRPlayerPoseClient renderPose  = VisorAPI.client()
                .getVRLocalPlayer()
                .getPoseData(PlayerPoseType.RENDER);
        float worldScale = renderPose.getWorldScale();

        Vector3f anchorPointWorld =
                anchorPose.getPositionAt(
                        anchorNormalX,
                        anchorNormalY,
                        anchorUseCursorBounds,
                        PlayerPoseType.RENDER
                );

        Vector3f originWorld     = new Vector3f(targetPose.getPosition());
        Vector3f targetPointWorld =
                targetPose.getPositionAt(
                        targetNormalX,
                        targetNormalY,
                        targetUseCursorBounds,
                        PlayerPoseType.RENDER
                );
        Vector3f worldOffsetOld = new Vector3f(targetPointWorld)
                .sub(originWorld);

        Matrix4f invTargetRot = new Matrix4f(targetPose.getRotation()).invert();
        Vector3f localOffset  = invTargetRot.transformDirection(worldOffsetOld, new Vector3f());

        Matrix4f newRot = new Matrix4f(anchorPose.getRotation())
                .mul(
                        new Matrix4f()
                                .rotationZYX(
                                        rotationOffset.z(),
                                        rotationOffset.y(),
                                        rotationOffset.x()
                                ),
                        new Matrix4f()
                );

        Vector3f worldOffsetNew = new Vector3f(localOffset).mul(worldScale);
        newRot.transformDirection(worldOffsetNew);

        Vector3f posOffScaled = new Vector3f(positionOffset).mul(worldScale);
        Vector3f posOffWorld  = new Vector3f(posOffScaled);
        anchorPose.getRotation().transformDirection(posOffWorld);

        Vector3f newOrigin = new Vector3f(anchorPointWorld)
                .add(posOffWorld)
                .sub(worldOffsetNew);

        targetPose.updateOnlyPosAndRotation(
                newOrigin,
                newRot
        );
    }

    /**
     * Anchors one overlay’s chosen point onto another overlay’s chosen point,
     * with optional positional and rotational offsets.
     *
     * @param targetOverlay the overlay to update
     * @param targetNormalX normalized X on the target quad(–1=left, +1=right)
     * @param targetNormalY normalized Y on the target quad(–1=bottom, +1=top)
     * @param targetCustomBounds the custom quad bounds in target overlay pixel units
     *                           (like cursor bounds but customizable).
     *                           Where expected value is: int[4] -> x,y,width,height
     * @param anchorOverlay the overlay to anchor to
     * @param anchorNormalX normalized X on the anchor quad(–1=left, +1=right)
     * @param anchorNormalY normalized Y on the anchor quad(–1=bottom, +1=top)
     * @param anchorCustomBounds the custom quad bounds in anchor overlay pixel units
     *                           (like cursor bounds but customizable).
     *                           Where expected value is: int[4] -> x,y,width,height
     * @param positionOffset extra translation in anchor’s local axes
     * @param rotationOffset extra Euler‐angle rotation after anchoring
     */
    public static void anchorWithOverlay(@NotNull VROverlay targetOverlay,
                                         float  targetNormalX,
                                         float  targetNormalY,
                                         int[] targetCustomBounds,
                                         @NotNull VROverlay anchorOverlay,
                                         float  anchorNormalX,
                                         float  anchorNormalY,
                                         int[] anchorCustomBounds,
                                         @NotNull Vector3fc positionOffset,
                                         @NotNull Vector3fc rotationOffset) {
        VROverlayPose targetPose = targetOverlay.getPose();
        VROverlayPose anchorPose = anchorOverlay.getPose();
        VRPlayerPoseClient renderPose  = VisorAPI.client()
                .getVRLocalPlayer()
                .getPoseData(PlayerPoseType.RENDER);
        float worldScale = renderPose.getWorldScale();

        Vector3f anchorPointWorld =
                anchorPose.getPositionAt(
                        anchorNormalX,
                        anchorNormalY,
                        anchorCustomBounds,
                        PlayerPoseType.RENDER
                );

        Vector3f originWorld     = new Vector3f(targetPose.getPosition());
        Vector3f targetPointWorld =
                targetPose.getPositionAt(
                        targetNormalX,
                        targetNormalY,
                        targetCustomBounds,
                        PlayerPoseType.RENDER
                );
        Vector3f worldOffsetOld = new Vector3f(targetPointWorld)
                .sub(originWorld);

        Matrix4f invTargetRot = new Matrix4f(targetPose.getRotation()).invert();
        Vector3f localOffset  = invTargetRot.transformDirection(worldOffsetOld, new Vector3f());

        Matrix4f newRot = new Matrix4f(anchorPose.getRotation())
                .mul(
                        new Matrix4f()
                                .rotationZYX(
                                        rotationOffset.z(),
                                        rotationOffset.y(),
                                        rotationOffset.x()
                                ),
                        new Matrix4f()
                );

        Vector3f worldOffsetNew = new Vector3f(localOffset).mul(worldScale);
        newRot.transformDirection(worldOffsetNew);

        Vector3f posOffScaled = new Vector3f(positionOffset).mul(worldScale);
        Vector3f posOffWorld  = new Vector3f(posOffScaled);
        anchorPose.getRotation().transformDirection(posOffWorld);

        Vector3f newOrigin = new Vector3f(anchorPointWorld)
                .add(posOffWorld)
                .sub(worldOffsetNew);

        targetPose.updateOnlyPosAndRotation(
                newOrigin,
                newRot
        );
    }

}
