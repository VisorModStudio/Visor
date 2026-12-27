package org.vmstudio.visor.core.client.provider.openxr;

import me.phoenixra.atumvr.api.enums.EyeType;
import me.phoenixra.atumvr.api.input.body.hand.AtumVRHandJoint;
import me.phoenixra.atumvr.api.input.body.hand.AtumVRHandView;
import me.phoenixra.atumvr.api.input.body.skeleton.AtumVRBodySkeletonJoint;
import me.phoenixra.atumvr.api.input.device.AtumVRDeviceController;
import me.phoenixra.atumvr.api.input.device.AtumVRDeviceHMD;
import me.phoenixra.atumvr.api.input.tracker.AtumVRTracker;
import me.phoenixra.atumvr.api.misc.pose.AtumVRPose;
import org.jetbrains.annotations.Nullable;
import me.phoenixra.atumvr.core.input.device.XRDeviceController;
import me.phoenixra.atumvr.core.input.device.XRDeviceHMD;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.client.settings.enums.FBTMode;
import org.vmstudio.visor.api.common.player.VRBodyPartType;
import org.vmstudio.visor.api.common.player.VRHandDataSource;
import org.vmstudio.visor.api.common.player.VRHandJointType;
import org.vmstudio.visor.api.common.player.VRPlayer;
import org.vmstudio.visor.api.common.utils.VRMathUtils;
import org.vmstudio.visor.core.client.player.pose.raw.RawControllerImpl;
import org.vmstudio.visor.core.client.player.pose.raw.RawPoseHandler;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorClientImpl;
import org.vmstudio.visor.core.client.player.pose.raw.RawHandImpl;
import org.vmstudio.visor.core.client.player.pose.raw.RawTrackerImpl;
import org.vmstudio.visor.core.client.player.fbt.FbtTrackerAssignment;
import org.vmstudio.visor.core.client.player.fbt.FbtTrackerCalibration;
import org.vmstudio.visor.core.client.player.fbt.FbtSkeletonCalibration;
import org.vmstudio.visor.core.client.player.fbt.FbtTrackerRole;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class XrRawPoseHandler extends RawPoseHandler {

    //parts that have raw tracker slots; head and hands come from the HMD/controller devices
    private static final VRBodyPartType[] TRACKER_PARTS = Arrays.stream(VRBodyPartType.values())
            .filter(part -> part != VRBodyPartType.HEAD
                    && part != VRBodyPartType.MAIN_HAND
                    && part != VRBodyPartType.OFFHAND)
            .toArray(VRBodyPartType[]::new);

    // fallback when the runtime gives no usable grip pose
    private static final Quaternionfc DEFAULT_AIM_TO_GRIP = new Quaternionf().rotateX((float) Math.toRadians(VRPlayer.DEFAULT_GUN_ANGLE));
    private static final float MIN_GRIP_DELTA = (float) Math.toRadians(10.0);

    private float gunAngleLogged = Float.NaN;

    //per frame tracker to role assignment, buffers reused between frames
    private final Map<VRBodyPartType, AtumVRTracker> trackerAssignment = new EnumMap<>(VRBodyPartType.class);
    private final Set<AtumVRTracker> trackerAssignmentUsed = new HashSet<>();
    private final Matrix4f calibratedTrackerPose = new Matrix4f();

    private final XrProvider provider;
    public XrRawPoseHandler(XrProvider provider){
        this.provider = provider;
    }

    @Override
    public void updatePose() {
        //HND
        var hmdDevice = provider.getInputHandler().getDevice(
                AtumVRDeviceHMD.ID, XRDeviceHMD.class
        );
        hmdData.setTracking(hmdDevice.isActive());

        hmdData.getDevicePoseMutable().set(hmdDevice.getPose().matrix());
        hmdData.getRotationMutable().set(hmdDevice.getPose().orientation());
        hmdData.getLeftEyePoseMutable()
                .set(hmdDevice.getEyePose(EyeType.LEFT).matrix());
        hmdData.getRightEyePoseMutable()
                .set(hmdDevice.getEyePose(EyeType.RIGHT).matrix());


        Matrix4f hmdRotation = hmdData.getRotationMutable();
        Matrix4f hmdPose = hmdData.getDevicePoseMutable();
        hmdRotation.set3x3(hmdPose);

        Vector3f headsetPos = hmdData.getPosition();
        hmdData.getPositionHistory().add(headsetPos);
        Vector3f vector3 = hmdData.getRotation()
                .transformDirection(new Vector3f(0.0F, -0.1F, 0.1F));
        hmdData.getPivotHistory()
                .add(new Vector3f(
                                vector3.x() + headsetPos.x,
                                vector3.y() + headsetPos.y,
                                vector3.z() + headsetPos.z
                        )
                );
        hmdData.getRotationHistory()
                .add(new Quaternionf().setFromNormalized(hmdRotation)
                        .rotateY(ClientContext.localPlayer.getPoseData(PlayerPoseType.TICK).getRotationY()));


        //LEFT CONTROLLER

        var controllerLeftDevice = provider.getInputHandler().getDevice(
                AtumVRDeviceController.ID_LEFT, XRDeviceController.class
        );
        controllerLeftData.setTracking(controllerLeftDevice.isActive());

        //---Aim
        controllerLeftData.getAimPoseMutable().set(
                controllerLeftDevice.getPose().matrix()
        );
        controllerLeftData.getAimRotationMutable().set(
                controllerLeftDevice.getPose().orientation()
        );

        //---Grip
        controllerLeftData.getGripPoseMutable().set(
                controllerLeftDevice.getGripPose().matrix()
        );
        controllerLeftData.getGripRotationMutable().set(
                controllerLeftDevice.getGripPose().orientation()
        );

        //---History
        controllerLeftData.getPositionHistory().add(
                controllerLeftData.getAimPosition()
        );

        controllerLeftData.getForwardHistory().add(
                controllerLeftData.getAimVector()
        );
        Vector3f upVec =  controllerLeftDevice.getPose().orientation()
                .transform(VRMathUtils.UP_VECTOR, new Vector3f());
        controllerLeftData.getUpHistory().add(upVec);


        //RIGHT CONTROLLER
        var controllerRightDevice = provider.getInputHandler().getDevice(
                AtumVRDeviceController.ID_RIGHT, XRDeviceController.class
        );
        controllerRightData.setTracking(controllerRightDevice.isActive());

        //---Aim
        controllerRightData.getAimPoseMutable().set(
                controllerRightDevice.getPose().matrix()
        );
        controllerRightData.getAimRotationMutable().set(
                controllerRightDevice.getPose().orientation()
        );

        //---Grip
        controllerRightData.getGripPoseMutable().set(
                controllerRightDevice.getGripPose().matrix()
        );
        controllerRightData.getGripRotationMutable().set(
                controllerRightDevice.getGripPose().orientation()
        );

        //---History
        controllerRightData.getPositionHistory().add(
                controllerRightData.getAimPosition()
        );

        controllerRightData.getForwardHistory().add(
                controllerRightData.getAimVector()
        );
        upVec =  controllerRightDevice.getPose().orientation()
                .transform(VRMathUtils.UP_VECTOR, new Vector3f());

        controllerRightData.getUpHistory().add(upVec);


        updateAimToGrip(controllerLeftData, controllerLeftDevice);
        updateAimToGrip(controllerRightData, controllerRightDevice);

        this.gunAngle = extractGunAngle(controllerLeftData.getAimToGripRotation());
        logAimToGrip();


        //TRACKERS
        if(trackersData.isTracking()){
            FBTMode fbtMode = VRClientSettings.isFbtEnabled()
                    ? VRClientSettings.resolveFbtMode()
                    : null;
            if(fbtMode == FBTMode.TRACKER){
                Collection<? extends AtumVRTracker> trackers = provider.getInputHandler().getTrackers();
                FbtTrackerAssignment.resolve(trackers, trackerAssignment, trackerAssignmentUsed);
                for(VRBodyPartType part : TRACKER_PARTS){
                    FbtTrackerRole role = FbtTrackerRole.fromPart(part);
                    AtumVRTracker tracker = role == null
                            ? null
                            : trackerAssignment.get(part);
                    AtumVRPose pose = tracker != null && tracker.isActive()
                            ? tracker.getPose()
                            : null;
                    if(pose == null){
                        updateTracker(
                                trackersData.getTracker(part),
                                (Matrix4f) null
                        );
                        continue;
                    }
                    FbtTrackerCalibration.Offset offset = FbtTrackerCalibration.getOffset(role);
                    if(offset == null){
                        updateTracker(
                                trackersData.getTracker(part),
                                pose
                        );
                    }else{
                        //tracker-local offset, applied as a right-multiply so it stays correct when the user moves
                        offset.applyTo(pose, calibratedTrackerPose);
                        updateTracker(
                                trackersData.getTracker(part),
                                calibratedTrackerPose
                        );
                    }
                }
            }else if(fbtMode == FBTMode.SKELETON){
                var skeleton = provider.getInputHandler().getVRBodySkeleton();
                FbtSkeletonCalibration.ensure(skeleton);
                for(VRBodyPartType part : TRACKER_PARTS){
                    FbtTrackerRole role = FbtTrackerRole.fromPart(part);
                    AtumVRBodySkeletonJoint joint = role == null
                            ? null
                            : role.getSkeletonJoint();
                    AtumVRPose pose = joint == null
                            ? null
                            : skeleton.getJointPose(joint);
                    if(pose == null){
                        updateTracker(
                                trackersData.getTracker(part),
                                (Matrix4f) null
                        );
                        continue;
                    }
                    FbtTrackerCalibration.Offset offset = FbtSkeletonCalibration.getOffset(role);
                    if(offset == null){
                        updateTracker(
                                trackersData.getTracker(part),
                                pose
                        );
                    }else{
                        //joint-local offset, applied as a right-multiply so it stays correct when the user moves
                        offset.applyTo(pose, calibratedTrackerPose);
                        updateTracker(
                                trackersData.getTracker(part),
                                calibratedTrackerPose
                        );
                    }
                }
            }else{
                for(VRBodyPartType part : TRACKER_PARTS){
                    trackersData.getTracker(part).setTracking(false);
                }
            }
        }

        //HANDS
        if(handsData.isTracking()){
            if(VRClientSettings.isHandTrackingEnabled()){
                var hands = provider.getInputHandler().getVRHands();
                updateHand(handsData.getLeftHand(), hands.getLeftHand());
                updateHand(handsData.getRightHand(), hands.getRightHand());
            }else{
                clearHand(handsData.getLeftHand());
                clearHand(handsData.getRightHand());
            }
        }
    }

    private static void updateAimToGrip(RawControllerImpl controllerData,
                                        XRDeviceController device){
        Quaternionf delta = controllerData.getAimToGripRotationMutable();
        if(!device.isActive() || !device.isGripActive()){
            delta.set(DEFAULT_AIM_TO_GRIP);
            return;
        }
        delta.set(device.getPose().orientation())
                .conjugate()
                .mul(device.getGripPose().orientation())
                .normalize();

        // some runtimes return the aim pose as grip too
        float angle = 2.0f * (float) Math.acos(Math.min(1.0f, Math.abs(delta.w)));
        if(angle < MIN_GRIP_DELTA){
            delta.set(DEFAULT_AIM_TO_GRIP);
        }
    }

    private static float extractGunAngle(Quaternionfc aimToGrip){
        Vector3f gripForward = aimToGrip.transform(
                new Vector3f(VRMathUtils.FORWARD_VECTOR)
        );
        return (float) Math.toDegrees(
                Math.atan2(gripForward.y, -gripForward.z)
        );
    }

    private void logAimToGrip(){
        if(Math.abs(gunAngle - gunAngleLogged) < 1.0f){
            return;
        }
        gunAngleLogged = gunAngle;
        var profile = provider.getInputHandler().getProfileSetHolder().getActiveProfile();
        var delta = controllerLeftData.getAimToGripRotation()
                .getEulerAnglesXYZ(new Vector3f());
        //logging this just in case of issue reports from players
        VisorClientImpl.LOGGER.info(
                "Controller aim->grip delta: pitch={} yaw={} roll={} (runtime='{}', profile={})",
                (float) Math.toDegrees(delta.x),
                (float) Math.toDegrees(delta.y),
                (float) Math.toDegrees(delta.z),
                provider.getSession().getInstance().getRuntimeName(),
                profile == null ? "none" : profile.getType().getXrPath()
        );
    }



    private void updateHand(RawHandImpl handData, AtumVRHandView handView){
        if(!handView.isTracked()){
            clearHand(handData);
            return;
        }
        handData.setDataSource(toDataSource(handView.getDataSource()));

        for(int i = 0; i < VRHandJointType.COUNT; i++){
            var jointData = handData.getJoint(VRHandJointType.fromIndex(i));
            AtumVRHandJoint joint = AtumVRHandJoint.fromIndex(i);
            AtumVRPose jointPose = handView.getJointPose(joint);
            if(jointPose == null){
                jointData.setTracking(false);
                continue;
            }
            jointData.getDevicePoseMutable().set(jointPose.matrix());
            jointData.getRotationMutable().set(jointPose.orientation());
            jointData.getRotationMutable().set3x3(jointData.getDevicePoseMutable());
            jointData.setRadius(handView.getJointRadius(joint));
            jointData.setTracking(true);
        }
        handData.setTracking(true);
    }

    private static void clearHand(RawHandImpl handData){
        handData.setTracking(false);
        handData.setDataSource(VRHandDataSource.UNKNOWN);
        for(int i = 0; i < VRHandJointType.COUNT; i++){
            handData.getJoint(VRHandJointType.fromIndex(i)).setTracking(false);
        }
    }

    private static VRHandDataSource toDataSource(AtumVRHandView.DataSource source){
        return switch (source){
            case HAND -> VRHandDataSource.HAND;
            case CONTROLLER -> VRHandDataSource.CONTROLLER;
            case UNKNOWN -> VRHandDataSource.UNKNOWN;
        };
    }

    private void updateTracker(RawTrackerImpl tracker, @Nullable AtumVRPose jointPose){
        if(jointPose == null){
            tracker.setTracking(false);
            return;
        }
        tracker.getDevicePoseMutable().set(jointPose.matrix());
        tracker.getRotationMutable().set(jointPose.orientation());
        commitTrackerPose(tracker);
    }

    private void updateTracker(RawTrackerImpl tracker, @Nullable Matrix4f jointPose){
        if(jointPose == null){
            tracker.setTracking(false);
            return;
        }
        tracker.getDevicePoseMutable().set(jointPose);
        tracker.getRotationMutable().set3x3(jointPose);
        commitTrackerPose(tracker);
    }

    private void commitTrackerPose(RawTrackerImpl tracker){
        Vector3f trackerPos = tracker.getPosition();
        tracker.getPositionHistory()
                .add(trackerPos);
        tracker.getRotationHistory()
                .add(new Quaternionf().setFromNormalized(tracker.getRotation())
                        .rotateY(ClientContext.localPlayer.getPoseData(PlayerPoseType.TICK).getRotationY()));
        tracker.setTracking(true);
    }
}
