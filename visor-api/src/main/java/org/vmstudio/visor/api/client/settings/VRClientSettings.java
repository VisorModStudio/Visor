package org.vmstudio.visor.api.client.settings;

import lombok.Getter;
import lombok.Setter;
import me.phoenixra.atumvr.api.enums.EyeType;
import me.phoenixra.atumvr.api.input.AtumVRInputHandler;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.VRPlayMode;
import org.vmstudio.visor.api.client.settings.enums.*;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.player.VRPlayer;
import org.vmstudio.visor.api.server.SupportedHeightMode;
import org.vmstudio.visor.api.server.SupportedMovement;
import org.vmstudio.visor.api.server.VRServerSettings;

public class VRClientSettings {


    @Getter @Setter
    @VROptionField(excludeForcedChange = true)
    protected static VRPlayMode vrPlayMode = VRPlayMode.ENABLED;


    //----Keyboard
    @Getter @Setter
    @VROptionField(key = "keyboard.layouts", category = VROptionCategory.GUI)
    protected static String keyboardLayoutsRaw = "ENGLISH";

    @Getter
    @VROptionField(key = "keyboard.auto_layout", category = VROptionCategory.GUI)
    protected static boolean keyboardAutoLayout = true;
    //---



    //----Movement

    @VROptionField(key = "mode", category = VROptionCategory.MOVEMENT)
    protected static MovementMode movementMode = MovementMode.CONTROLLER;

    @VROptionField(key = "rotation_mode", category = VROptionCategory.MOVEMENT)
    protected static RotationMode rotationMode = RotationMode.HMD;

    @VROptionField(key = "rotation_fly_mode", category = VROptionCategory.MOVEMENT)
    protected static RotationMode rotationFlyMode = RotationMode.OFFHAND;

    @Getter
    @VROptionField(key = "world_rotation.step", category = VROptionCategory.MOVEMENT)
    protected static float worldRotationStep = 45f;
    @Getter
    @VROptionField(key = "world_rotation.smooth_sensitivity", category = VROptionCategory.MOVEMENT)
    protected static float worldRotationSmoothSensitivity = 0.06f;

    @Getter
    @VROptionField(key = "walk_up", category = VROptionCategory.MOVEMENT)
    protected static boolean walkUpEnabled = true;

    @Getter
    @VROptionField(key = "compatible_look_direction", category = VROptionCategory.MOVEMENT)
    protected static boolean compatibleLookDirection = true;

    @Getter
    @VROptionField(key = "treadmill.enabled", category = VROptionCategory.MOVEMENT)
    protected static boolean treadmillEnabled = false;

    @Getter
    @VROptionField(key = "treadmill.speed_scale", category = VROptionCategory.MOVEMENT)
    protected static float treadmillSpeedScale = 1.0f;



    @Getter
    @VROptionField(key = "auto_sprint", category = VROptionCategory.MOVEMENT)
    protected static boolean autoSprint = true;

    @Getter
    @VROptionField(key = "movement.sprintThreshold")
    protected static float sprintThreshold = 0.9f;


    //----Rendering
    @Getter
    @VROptionField(key = "world_scale", category = VROptionCategory.RENDERING)
    protected static float worldScale = 1.0f;

    @Getter
    @VROptionField(key = "mirror_mode", category = VROptionCategory.RENDERING)
    protected static MirrorMode mirrorMode = MirrorMode.CROPPED;

    @Getter
    @VROptionField(key = "mirror_eye", category = VROptionCategory.RENDERING)
    protected static EyeType mirrorEye = EyeType.LEFT;

    @Getter
    protected static float eyesFovScale = 1f;

    //FOV changes detection, to apply properly
    @Getter
    private static float eyeFovScaleCurrent = 1.0f;
    @Getter @Setter
    private static boolean eyeFovChanged = false;

    @Getter
    @VROptionField(key = "render_scale", category = VROptionCategory.RENDERING)
    protected static float renderScaleFactor = 1.0f;

    @Getter
    @VROptionField(key = "scaling_filter", category = VROptionCategory.RENDERING)
    protected static ScalingFilter scalingFilter = ScalingFilter.LANCZOS;

    @Getter
    @VROptionField(key = "mirror_smooth", category = VROptionCategory.RENDERING)
    protected static float mirrorSmooth = 0.0F;

    @Getter
    @VROptionField(key = "mirror_level_horizon", category = VROptionCategory.RENDERING)
    protected static boolean mirrorLevelHorizon = false;

    @Getter
    protected static final float mirrorCrop = 0.15F;
    //

    @Getter
    @VROptionField(key = "dh_mirror_passes", category = VROptionCategory.RENDERING)
    protected static boolean dhMirrorPasses = false;

    @Getter
    @VROptionField(key = "graphics_api", category = VROptionCategory.RENDERING)
    protected static GraphicsApi graphicsApi = GraphicsApi.AUTO;

    //----Shaders
    @Getter
    @VROptionField(key = "per_eye_pipelines", category = VROptionCategory.RENDERING_SHADERS)
    protected static boolean shaderPerEyePipelines = true;

    @Getter
    @VROptionField(key = "shared_shadows", category = VROptionCategory.RENDERING_SHADERS)
    protected static boolean shaderSharedShadows = false;

    @Getter
    @VROptionField(key = "shared_ssbo", category = VROptionCategory.RENDERING_SHADERS)
    protected static boolean shaderSharedSsbo = true;

    //----Effects
    @Getter
    @VROptionField(key = "self_shadow", category = VROptionCategory.RENDERING_EFFECTS)
    protected static boolean selfShadowEnabled = true;

    //----Eye Effects
    @Getter
    @VROptionField(key = "low_health_indicator", category = VROptionCategory.RENDERING_EFFECTS_EYE_EFFECTS)
    protected static boolean lowHealthIndicatorEnabled = true;

    @Getter
    @VROptionField(key = "hit_indicator", category = VROptionCategory.RENDERING_EFFECTS_EYE_EFFECTS)
    protected static boolean hitIndicatorEnabled = true;

    @Getter
    @VROptionField(key = "freeze", category = VROptionCategory.RENDERING_EFFECTS_EYE_EFFECTS)
    protected static boolean freezeEffectEnabled = true;

    @Getter
    @VROptionField(key = "pumpkin", category = VROptionCategory.RENDERING_EFFECTS_EYE_EFFECTS)
    protected static boolean pumpkinEffectEnabled = true;

    // ---- VR Body rendering
    @Getter @Setter
    @VROptionField
    protected static String defaultVrBody = "hands_only";

    @Getter
    @VROptionField(key = "enabled", category = VROptionCategory.VR_BODY_FBT)
    protected static boolean fbtEnabled = false;

    @Getter
    @VROptionField(key = "mode", category = VROptionCategory.VR_BODY_FBT)
    protected static FBTMode fbtMode = FBTMode.TRACKER;

    //----FBT Tracker roles
    @Getter @Setter
    @VROptionField(key = "tracker_role.waist", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleWaist = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.chest", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleChest = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.left_elbow", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleLeftElbow = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.right_elbow", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleRightElbow = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.left_knee", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleLeftKnee = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.right_knee", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleRightKnee = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.left_ankle", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleLeftAnkle = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.right_ankle", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleRightAnkle = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.left_foot", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleLeftFoot = "auto";

    @Getter @Setter
    @VROptionField(key = "tracker_role.right_foot", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerRoleRightFoot = "auto";
    //----FBT Tracker calibration offsets

    @Getter @Setter
    @VROptionField(key = "tracker_offset.waist", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetWaist = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.chest", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetChest = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.left_elbow", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetLeftElbow = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.right_elbow", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetRightElbow = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.left_knee", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetLeftKnee = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.right_knee", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetRightKnee = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.left_ankle", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetLeftAnkle = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.right_ankle", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetRightAnkle = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.left_foot", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetLeftFoot = "";

    @Getter @Setter
    @VROptionField(key = "tracker_offset.right_foot", category = VROptionCategory.VR_BODY_FBT,
            excludeForcedChange = true)
    protected static String fbtTrackerOffsetRightFoot = "";

    @Getter
    @VROptionField(key = "hand_tracking", category = VROptionCategory.VR_BODY)
    protected static boolean handTrackingEnabled = false;

    @Getter
    @VROptionField(key = "body_haptics", category = VROptionCategory.VR_BODY)
    protected static boolean bodyHapticsEnabled = false;

    @Getter
    @VROptionField
    protected static float playerModelArmsScale = 0.5F;
    @Getter
    @VROptionField
    protected static float playerModelBodyScale = 1.0F;
    @Getter
    @VROptionField
    protected static float playerModelLegScale = 1.0F;



    //----Main menu
    @Getter
    @VROptionField(key = "main_menu.scene")
    protected static MainMenuSceneMode mainMenuScene = MainMenuSceneMode.SKY;

    @Getter
    @VROptionField(key = "main_menu.panorama.front")
    protected static String panoramaFront = "visor:textures/mainmenu/panorama_front.png";
    @Getter
    @VROptionField(key = "main_menu.panorama.back")
    protected static String panoramaBack = "visor:textures/mainmenu/panorama_back.png";
    @Getter
    @VROptionField(key = "main_menu.panorama.right")
    protected static String panoramaRight = "visor:textures/mainmenu/panorama_right.png";
    @Getter
    @VROptionField(key = "main_menu.panorama.left")
    protected static String panoramaLeft = "visor:textures/mainmenu/panorama_left.png";
    @Getter
    @VROptionField(key = "main_menu.panorama.up")
    protected static String panoramaUp = "visor:textures/mainmenu/panorama_up.png";
    @Getter
    @VROptionField(key = "main_menu.panorama.below")
    protected static String panoramaBelow = "visor:textures/mainmenu/panorama_below.png";

    @Getter
    @VROptionField(key = "main_menu.floor")
    protected static String mainMenuFloor = "minecraft:textures/block/moss_block.png";


    //----GUI && HUD
    @Getter
    @VROptionField(key = "settings_text_scale", category = VROptionCategory.GUI)
    protected static float settingsTextScale = 0.85f;

    @Getter
    @VROptionField(key = "gui.scale")
    protected static float guiScale = 0;

    @Getter
    @VROptionField(key = "hud_disabled", category = VROptionCategory.GUI_HOTBAR)
    protected static boolean hudDisableHotBar = true;

    @Getter
    @VROptionField(key = "center_radius", category = VROptionCategory.GUI_HOTBAR)
    protected static float hotBarCenterRadius = 50;

    @Getter
    @VROptionField(key = "hysteresis_margin", category = VROptionCategory.GUI_HOTBAR)
    protected static float hotBarHysteresisMargin = 7;

    @Getter
    @VROptionField(key = "slot_numbers", category = VROptionCategory.GUI_HOTBAR)
    protected static boolean hotBarSlotNumbers = false;


    //----


    //----Third Person Mirror
    @Getter
    @VROptionField(key = "fov", category = VROptionCategory.RENDERING_THIRD_PERSON)
    protected static float thirdPersonFov = 40;
    @Getter
    @VROptionField(key = "camera.blockPos.x", category = VROptionCategory.RENDERING_THIRD_PERSON)
    protected static float thirdPersonCameraPosX = -1.0f;
    @Getter
    @VROptionField(key = "camera.blockPos.y", category = VROptionCategory.RENDERING_THIRD_PERSON)
    protected static float thirdPersonCameraPosY = 2.4f;
    @Getter
    @VROptionField(key = "camera.blockPos.z", category = VROptionCategory.RENDERING_THIRD_PERSON)
    protected static float thirdPersonCameraPosZ = 2.75f;

    @Getter
    @VROptionField(key = "camera.rotation", category = VROptionCategory.RENDERING_THIRD_PERSON)
    protected static Quaternionfc thirdPersonCameraRotation
            = new Quaternionf(0.2246, 0.1873, 0.0440, -0.9552);


    //----Mixed Reality Mirror
    @Getter
    @VROptionField(key = "render_hands", category = VROptionCategory.RENDERING_MIXED_REALITY)
    protected static boolean mixedRealityRenderHands = false;

    @Getter
    @VROptionField(key = "as_grid_2_x_2", category = VROptionCategory.RENDERING_MIXED_REALITY)
    protected static boolean mixedRealityAsGrid2x2 = true;

    @Getter
    @VROptionField(key = "with_first_person", category = VROptionCategory.RENDERING_MIXED_REALITY)
    protected static boolean mixedRealityWithFirstPerson = true;

    @Getter
    @VROptionField(key = "alpha_mask", category = VROptionCategory.RENDERING_MIXED_REALITY)
    protected static boolean mixedRealityAlphaMask = false;

    @Getter
    @VROptionField(key = "fov", category = VROptionCategory.RENDERING_MIXED_REALITY)
    protected static float mixedRealityFov = 40;

    @Getter
    @VROptionField(key = "keyColor", category = VROptionCategory.RENDERING_MIXED_REALITY)
    protected static AtumColor mixedRealityKeyColor = AtumColor.immutable(0, 0, 0, 255);

    @Getter
    @VROptionField(key = "aspectRatio", category = VROptionCategory.RENDERING_MIXED_REALITY)
    protected static float mixedRealityAspectRatio = 16F / 9F;

    //

    // ---- IMMERSION

    @Getter
    @VROptionField(key = "room_sneak", category = VROptionCategory.IMMERSION)
    protected static boolean roomSneakEnabled = true;

    @Getter
    @VROptionField(key = "room_crawl", category = VROptionCategory.IMMERSION)
    protected static boolean roomCrawlEnabled = true;

    @Getter
    @VROptionField(key = "room_climb", category = VROptionCategory.IMMERSION)
    protected static boolean roomClimbEnabled = true;

    @Getter
    @VROptionField(key = "room_jump", category = VROptionCategory.IMMERSION)
    protected static boolean roomJumpEnabled = true;

    @Getter
    @VROptionField(key = "room_swim", category = VROptionCategory.IMMERSION)
    protected static boolean roomSwimEnabled = true;

    @Getter
    @VROptionField(key = "room_dismount_vehicle", category = VROptionCategory.IMMERSION)
    protected static boolean roomDismountVehicleEnabled = true;

    @Getter
    @VROptionField(key = "room_boat_rowing", category = VROptionCategory.IMMERSION)
    protected static boolean roomBoatRowingEnabled = true;

    @Getter
    @VROptionField(key = "room_consume", category = VROptionCategory.IMMERSION)
    protected static boolean roomConsumeEnabled = true;


    @Getter
    @VROptionField(key = "room_sneak.threshold", category = VROptionCategory.IMMERSION_ADVANCED)
    protected static float roomSneakThreshold = 0.85f;

    @Getter
    @VROptionField(key = "room_crawl.threshold", category = VROptionCategory.IMMERSION_ADVANCED)
    protected static float roomCrawlThreshold = 0.7f;

    @Getter
    @VROptionField(key = "room_jump.threshold", category = VROptionCategory.IMMERSION_ADVANCED)
    protected static float roomJumpThreshold = 1.05f;

    @Getter
    @VROptionField(key = "swing.speed_threshold", category = VROptionCategory.IMMERSION_ADVANCED)
    protected static float swingSpeedThreshold = 3.0f;

    @Getter
    @VROptionField(key = "swing.in_creative", category = VROptionCategory.IMMERSION_ADVANCED)
    protected static boolean swingInCreative = true;

    // ---- PLAYER HEIGHT

    @Setter
    @VROptionField(key = "mode", category = VROptionCategory.VR_BODY_HEIGHT, excludeForcedChange = true)
    protected static HeightMode heightMode = HeightMode.MATCH_MODEL;

    @Getter @Setter
    @VROptionField(key = "adjustment", category = VROptionCategory.VR_BODY_HEIGHT, excludeForcedChange = true)
    protected static HeightAdjustment heightAdjustment = HeightAdjustment.CAMERA_OFFSET;

    @Getter @Setter
    @VROptionField(key = "units", category = VROptionCategory.VR_BODY_HEIGHT, excludeForcedChange = true)
    protected static HeightUnits heightUnits = HeightUnits.METRIC;

    @Getter @Setter
    @VROptionField(key = "auto", category = VROptionCategory.VR_BODY_HEIGHT, excludeForcedChange = true)
    protected static boolean heightAuto = true;

    @Setter
    @VROptionField(key = "standing", category = VROptionCategory.VR_BODY_HEIGHT, excludeForcedChange = true)
    protected static float fullHeight = -1.0f;

    @Getter @Setter
    protected static float fullHeightApplied = VRPlayer.DEFAULT_FULL_HEIGHT;

    //----OTHER
    public static final float MIN_HEIGHT = VRPlayer.DEFAULT_FULL_HEIGHT / 4;


    public static boolean isLeftHanded() {
        return Minecraft.getInstance().options.mainHand().get() == HumanoidArm.LEFT;
    }
    public static void setLeftHanded(boolean leftHanded) {
        var mc = Minecraft.getInstance();
        mc.options.mainHand().set(HandType.MAIN.asHumanoidArm(leftHanded));
        mc.options.save();
    }

    public static MovementMode getMoveMode(Player player) {
        var out = movementMode;
        var supported = VRServerSettings.getSupportedMovement();
        if (supported != SupportedMovement.BOTH) {
            out = supported == SupportedMovement.CONTROLLER
                    ? MovementMode.CONTROLLER
                    : MovementMode.TELEPORT;
        }
        if (player.isPassenger()
                || (!player.isPassenger()
                && player.getAbilities().flying)) {
            out = MovementMode.CONTROLLER;
        }
        return out;
    }

    public static RotationMode getRotationMode() {
        var player = Minecraft.getInstance().player;
        if(player != null
                && !player.isPassenger()
                && player.getAbilities().flying){
            return rotationFlyMode;
        }
        return rotationMode;
    }

    public static void updateThirdPersonCamera(@NotNull Vector3fc position,
                                               @NotNull Quaternionfc rotation){
        thirdPersonCameraPosX = position.x();
        thirdPersonCameraPosY = position.y();
        thirdPersonCameraPosZ = position.z();
        thirdPersonCameraRotation = new Quaternionf(rotation);
    }


    public static void setEyeFovScaleCurrent(float value) {
        eyeFovScaleCurrent = value;
        eyeFovChanged = true;
    }




    public static boolean isFullHeightMeasured() {
        return fullHeight >= MIN_HEIGHT;
    }

    public static float getFullHeight() {
        return isFullHeightMeasured() ? fullHeight : VRPlayer.DEFAULT_FULL_HEIGHT;
    }


    public static HeightMode getHeightMode() {
        var supported = VRServerSettings.getSupportedHeightMode();
        if (supported != SupportedHeightMode.BOTH) {
            return supported == SupportedHeightMode.MATCH_MODEL
                    ? HeightMode.MATCH_MODEL
                    : HeightMode.REAL_SIZE;
        }
        return heightMode;
    }

    public static float getHeightFactor() {
        if (getHeightMode() == HeightMode.REAL_SIZE
                || heightAdjustment != HeightAdjustment.WORLD_SCALE) {
            return 1.0f;
        }
        return VRPlayer.DEFAULT_FULL_HEIGHT / fullHeightApplied;
    }

    public static float getCameraOffset() {
        if (getHeightMode() == HeightMode.REAL_SIZE
                || heightAdjustment != HeightAdjustment.CAMERA_OFFSET) {
            return 0.0f;
        }
        return VRPlayer.DEFAULT_FULL_HEIGHT - fullHeightApplied;
    }

    public static float getModelHeightRatio() {
        float measured = getFullHeight();
        if (getHeightMode() == HeightMode.REAL_SIZE
                || heightAdjustment != HeightAdjustment.CAMERA_OFFSET) {
            return measured / VRPlayer.DEFAULT_FULL_HEIGHT;
        }
        return (VRPlayer.DEFAULT_FULL_HEIGHT - fullHeightApplied + measured) / VRPlayer.DEFAULT_FULL_HEIGHT;
    }

    public static boolean isLimitedSurvivalTeleport() {
        return true; //leave it, for later easier navigation in code to change movement
    }



    public static void setBodyHapticsEnabled(boolean flag) {
        VRClientSettings.bodyHapticsEnabled = flag;
        VisorAPI.client().getVrProvider().getInputHandler()
                .setBodyHapticsEnabled(flag);
    }

    public static void setHandTrackingEnabled(boolean flag) {
        VRClientSettings.handTrackingEnabled = flag;
        VisorAPI.client().getVrProvider().getInputHandler()
                .setHandTrackingEnabled(flag);
    }

    public static void setFbtEnabled(boolean flag) {
        VRClientSettings.fbtEnabled = flag;
        applyFbtSettings();
    }

    public static void setFbtMode(FBTMode mode) {
        VRClientSettings.fbtMode = mode;
        applyFbtSettings();
    }

    /**
     * Resolve the effective FBT mode for the active runtime
     *
     * @return the saved mode if it is supported, the other mode if only it is supported,
     *         null when neither mode is supported
     */
    public static @Nullable FBTMode resolveFbtMode() {
        var inputHandler = inputHandler();
        if(inputHandler == null){
            return null;
        }
        if(fbtMode == FBTMode.TRACKER){
            if(inputHandler.isBodyTrackersSupported()){
                return FBTMode.TRACKER;
            }
            return inputHandler.isBodySkeletonSupported() ? FBTMode.SKELETON : null;
        }
        if(inputHandler.isBodySkeletonSupported()){
            return FBTMode.SKELETON;
        }
        return inputHandler.isBodyTrackersSupported() ? FBTMode.TRACKER : null;
    }

    /**
     * If the given FBT mode is supported by the active runtime
     */
    public static boolean isFbtModeSupported(FBTMode mode) {
        var inputHandler = inputHandler();
        if(inputHandler == null){
            return false;
        }
        return mode == FBTMode.TRACKER
                ? inputHandler.isBodyTrackersSupported()
                : inputHandler.isBodySkeletonSupported();
    }

    /**
     * Next FBT mode value, skipping an unsupported mode
     */
    public static FBTMode nextFbtMode(FBTMode current) {
        FBTMode next = current == FBTMode.TRACKER ? FBTMode.SKELETON : FBTMode.TRACKER;
        return isFbtModeSupported(next) ? next : current;
    }

    private static void applyFbtSettings() {
        var inputHandler = inputHandler();
        if(inputHandler == null){
            return;
        }
        FBTMode mode = resolveFbtMode();
        inputHandler.setBodyTrackingEnabled(fbtEnabled && mode == FBTMode.TRACKER);
        inputHandler.setBodySkeletonEnabled(fbtEnabled && mode == FBTMode.SKELETON);
    }

    private static @Nullable AtumVRInputHandler inputHandler() {
        var client = VisorAPI.client();
        if(client == null){
            return null;
        }
        var provider = client.getVrProvider();
        return provider == null ? null : provider.getInputHandler();
    }

    public static void setTreadmillEnabled(boolean flag) {
        VRClientSettings.treadmillEnabled = flag;
        VisorAPI.client().getVrProvider().getInputHandler()
                .setTreadmillEnabled(flag);
    }


    public static void applySettingsToVR() {
        var inputHandler = VisorAPI.client().getVrProvider().getInputHandler();
        applyFbtSettings();
        inputHandler.setHandTrackingEnabled(handTrackingEnabled);
        inputHandler.setTreadmillEnabled(treadmillEnabled);
        inputHandler.setBodyHapticsEnabled(bodyHapticsEnabled);
    }
}
