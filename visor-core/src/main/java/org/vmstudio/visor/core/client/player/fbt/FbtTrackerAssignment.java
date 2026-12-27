package org.vmstudio.visor.core.client.player.fbt;

import me.phoenixra.atumvr.api.input.tracker.AtumVRTracker;
import me.phoenixra.atumvr.api.input.tracker.AtumVRViveTracker;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.common.player.VRBodyPartType;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Assignment of connected body trackers to standard positions.
 * <p>
 *     Explicit role selections take priority and strictly
 *     disable their role when the selected tracker is not
 *     connected. Remaining roles are matched automatically
 *     in passes of decreasing certainty: vive role, name,
 *     serial. A tracker drives at most one role.
 * </p>
 */
public final class FbtTrackerAssignment {

    private FbtTrackerAssignment() {
    }

    /**
     * Resolve which tracker drives each role
     *
     * @param trackers the connected body trackers
     * @param result   the map to fill, keyed by body part;
     *                 a null value means the role is disabled
     * @param used     the reusable set of assigned trackers
     */
    public static void resolve(@NotNull Collection<? extends AtumVRTracker> trackers,
                               @NotNull Map<VRBodyPartType, AtumVRTracker> result,
                               @NotNull Set<AtumVRTracker> used) {
        result.clear();
        used.clear();
        if(trackers.isEmpty()){
            return;
        }

        //explicit selections; a missing tracker strictly disables the role
        for(FbtTrackerRole role : FbtTrackerRole.values()){
            String selection = role.getSavedSelection();
            if(selection == null || selection.isEmpty() || FbtTrackerRole.AUTO.equals(selection)){
                continue;
            }
            if(FbtTrackerRole.NONE.equals(selection)){
                result.put(role.getPart(), null);
                continue;
            }
            for(AtumVRTracker tracker : trackers){
                if(used.contains(tracker)){
                    continue;
                }
                if(FbtTrackerRole.matchesStableId(tracker, selection)){
                    result.put(role.getPart(), tracker);
                    used.add(tracker);
                    break;
                }
            }
        }

        //automatic passes
        assignByPass(trackers, result, used,
                (tracker, role) -> tracker instanceof AtumVRViveTracker
                        && ((AtumVRViveTracker) tracker).getRole().getBodyJoint() == role.getJoint());
        assignByPass(trackers, result, used,
                (tracker, role) -> matchKeywords(tracker.getName(), role));
        assignByPass(trackers, result, used,
                (tracker, role) -> matchKeywords(tracker.getSerial(), role));
    }

    private static void assignByPass(@NotNull Collection<? extends AtumVRTracker> trackers,
                                     @NotNull Map<VRBodyPartType, AtumVRTracker> result,
                                     @NotNull Set<AtumVRTracker> used,
                                     @NotNull PassMatcher matcher) {
        for(FbtTrackerRole role : FbtTrackerRole.values()){
            if(result.containsKey(role.getPart())){
                continue;
            }
            for(AtumVRTracker tracker : trackers){
                if(used.contains(tracker)){
                    continue;
                }
                if(matcher.matches(tracker, role)){
                    result.put(role.getPart(), tracker);
                    used.add(tracker);
                    break;
                }
            }
        }
    }

    private static boolean matchKeywords(@NotNull String text,
                                         @NotNull FbtTrackerRole role) {
        String haystack = text.toLowerCase(Locale.ROOT);
        if(haystack.isEmpty()){
            return false;
        }
        switch(role){
            case WAIST:
                return haystack.contains("waist") || haystack.contains("hip")
                        || haystack.contains("lowback");
            case CHEST:
                return haystack.contains("chest") || haystack.contains("torso");
            default:
                break;
        }
        boolean left = haystack.contains("left");
        boolean right = haystack.contains("right");
        if(left == right){
            return false;
        }
        boolean wantLeft = role == FbtTrackerRole.LEFT_ELBOW
                || role == FbtTrackerRole.LEFT_KNEE
                || role == FbtTrackerRole.LEFT_ANKLE
                || role == FbtTrackerRole.LEFT_FOOT;
        if(wantLeft != left){
            return false;
        }
        return switch(role){
            case LEFT_ELBOW, RIGHT_ELBOW -> haystack.contains("elbow");
            case LEFT_KNEE, RIGHT_KNEE -> haystack.contains("knee");
            case LEFT_ANKLE, RIGHT_ANKLE -> haystack.contains("ankle");
            case LEFT_FOOT, RIGHT_FOOT -> haystack.contains("foot") || haystack.contains("shoe");
            default -> false;
        };
    }

    private interface PassMatcher {
        boolean matches(@NotNull AtumVRTracker tracker,
                        @NotNull FbtTrackerRole role);
    }
}
