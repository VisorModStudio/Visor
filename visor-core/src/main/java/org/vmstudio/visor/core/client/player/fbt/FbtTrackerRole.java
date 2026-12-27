package org.vmstudio.visor.core.client.player.fbt;

import lombok.Getter;
import me.phoenixra.atumvr.api.input.body.AtumVRBodyJoint;
import me.phoenixra.atumvr.api.input.body.skeleton.AtumVRBodySkeletonJoint;
import me.phoenixra.atumvr.api.input.tracker.AtumVRTracker;
import me.phoenixra.atumvr.api.input.tracker.AtumVRViveTracker;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.common.player.VRBodyPartType;

/**
 * A standard body position a physical body tracker
 * can be assigned to in tracker mode
 */
public enum FbtTrackerRole {

    // Body Main
    WAIST("waist", VRBodyPartType.WAIST, AtumVRBodyJoint.WAIST, AtumVRBodySkeletonJoint.HIPS),
    CHEST("chest", VRBodyPartType.CHEST, AtumVRBodyJoint.CHEST, AtumVRBodySkeletonJoint.CHEST),

    // Body Arms
    LEFT_ELBOW("left_elbow", VRBodyPartType.LEFT_ELBOW, AtumVRBodyJoint.LEFT_ELBOW, AtumVRBodySkeletonJoint.LEFT_ARM_LOWER),
    RIGHT_ELBOW("right_elbow", VRBodyPartType.RIGHT_ELBOW, AtumVRBodyJoint.RIGHT_ELBOW, AtumVRBodySkeletonJoint.RIGHT_ARM_LOWER),

    // Body Legs
    LEFT_KNEE("left_knee", VRBodyPartType.LEFT_KNEE, AtumVRBodyJoint.LEFT_KNEE, AtumVRBodySkeletonJoint.LEFT_LOWER_LEG),
    RIGHT_KNEE("right_knee", VRBodyPartType.RIGHT_KNEE, AtumVRBodyJoint.RIGHT_KNEE, AtumVRBodySkeletonJoint.RIGHT_LOWER_LEG),

    LEFT_ANKLE("left_ankle", VRBodyPartType.LEFT_ANKLE, AtumVRBodyJoint.LEFT_ANKLE, AtumVRBodySkeletonJoint.LEFT_FOOT_ANKLE),
    RIGHT_ANKLE("right_ankle", VRBodyPartType.RIGHT_ANKLE, AtumVRBodyJoint.RIGHT_ANKLE, AtumVRBodySkeletonJoint.RIGHT_FOOT_ANKLE),

    LEFT_FOOT("left_foot", VRBodyPartType.LEFT_FOOT, AtumVRBodyJoint.LEFT_FOOT, AtumVRBodySkeletonJoint.LEFT_FOOT_BALL),
    RIGHT_FOOT("right_foot", VRBodyPartType.RIGHT_FOOT, AtumVRBodyJoint.RIGHT_FOOT, AtumVRBodySkeletonJoint.RIGHT_FOOT_BALL),
    ;

    /**
     * Saved value meaning automatic assignment
     */
    public static final String AUTO = "auto";
    /**
     * Saved value meaning no tracker for the role
     */
    public static final String NONE = "none";

    @Getter
    private final String key;
    @Getter
    private final VRBodyPartType part;
    @Getter
    private final AtumVRBodyJoint joint;
    @Getter
    private final AtumVRBodySkeletonJoint skeletonJoint;

    FbtTrackerRole(@NotNull String key,
                   @NotNull VRBodyPartType part,
                   @NotNull AtumVRBodyJoint joint,
                   @NotNull AtumVRBodySkeletonJoint skeletonJoint) {
        this.key = key;
        this.part = part;
        this.joint = joint;
        this.skeletonJoint = skeletonJoint;
    }

    /**
     * Get the language key of the role name
     */
    public String langKey() {
        return "visor.options.vr_body.fbt.tracker_role." + key;
    }

    /**
     * Build a stable identification string of a tracker,
     * used to persist role selections between sessions
     *
     * @param tracker the tracker
     * @return the stable id
     */
    public static @NotNull String stableId(@NotNull AtumVRTracker tracker) {
        if(tracker instanceof AtumVRViveTracker vive){
            return "vive:" + vive.getRole().getKey();
        }
        String serial = tracker.getSerial();
        if(!serial.isEmpty()){
            return "serial:" + serial;
        }
        return "name:" + tracker.getName();
    }

    /**
     * If the tracker matches a saved stable id
     */
    public static boolean matchesStableId(@NotNull AtumVRTracker tracker,
                                          @NotNull String stableId) {
        return stableId(tracker).equals(stableId);
    }

    /**
     * Get the role driving a body part, or null if the part
     * is not driven by a physical tracker
     */
    public static @Nullable FbtTrackerRole fromPart(@NotNull VRBodyPartType part) {
        for(FbtTrackerRole role : values()){
            if(role.part == part){
                return role;
            }
        }
        return null;
    }

    /**
     * Get the saved selection of the role
     * (auto, none or a stable tracker id)
     */
    public @NotNull String getSavedSelection() {
        return switch(this){
            case WAIST -> VRClientSettings.getFbtTrackerRoleWaist();
            case CHEST -> VRClientSettings.getFbtTrackerRoleChest();
            case LEFT_ELBOW -> VRClientSettings.getFbtTrackerRoleLeftElbow();
            case RIGHT_ELBOW -> VRClientSettings.getFbtTrackerRoleRightElbow();
            case LEFT_KNEE -> VRClientSettings.getFbtTrackerRoleLeftKnee();
            case RIGHT_KNEE -> VRClientSettings.getFbtTrackerRoleRightKnee();
            case LEFT_ANKLE -> VRClientSettings.getFbtTrackerRoleLeftAnkle();
            case RIGHT_ANKLE -> VRClientSettings.getFbtTrackerRoleRightAnkle();
            case LEFT_FOOT -> VRClientSettings.getFbtTrackerRoleLeftFoot();
            case RIGHT_FOOT -> VRClientSettings.getFbtTrackerRoleRightFoot();
        };
    }

    /**
     * Save the selection of the role
     *
     * @param selection auto, none or a stable tracker id
     */
    public void setSavedSelection(@NotNull String selection) {
        switch(this){
            case WAIST -> VRClientSettings.setFbtTrackerRoleWaist(selection);
            case CHEST -> VRClientSettings.setFbtTrackerRoleChest(selection);
            case LEFT_ELBOW -> VRClientSettings.setFbtTrackerRoleLeftElbow(selection);
            case RIGHT_ELBOW -> VRClientSettings.setFbtTrackerRoleRightElbow(selection);
            case LEFT_KNEE -> VRClientSettings.setFbtTrackerRoleLeftKnee(selection);
            case RIGHT_KNEE -> VRClientSettings.setFbtTrackerRoleRightKnee(selection);
            case LEFT_ANKLE -> VRClientSettings.setFbtTrackerRoleLeftAnkle(selection);
            case RIGHT_ANKLE -> VRClientSettings.setFbtTrackerRoleRightAnkle(selection);
            case LEFT_FOOT -> VRClientSettings.setFbtTrackerRoleLeftFoot(selection);
            case RIGHT_FOOT -> VRClientSettings.setFbtTrackerRoleRightFoot(selection);
        }
    }
}
