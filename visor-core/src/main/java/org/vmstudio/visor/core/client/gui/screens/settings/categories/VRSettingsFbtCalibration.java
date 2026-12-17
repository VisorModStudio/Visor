package org.vmstudio.visor.core.client.gui.screens.settings.categories;

import me.phoenixra.atumvr.api.input.device.AtumVRDeviceController;
import me.phoenixra.atumvr.api.input.device.AtumVRDeviceHMD;
import me.phoenixra.atumvr.api.input.tracker.AtumVRTracker;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.helpers.GuiScaleHelper;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.common.player.VRBodyPartType;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.screens.settings.OptionWidgetEntry;
import org.vmstudio.visor.core.client.gui.screens.settings.VROptionsSet;
import org.vmstudio.visor.core.client.gui.screens.settings.VRSettingsScreen;
import org.vmstudio.visor.core.client.player.fbt.FbtTrackerAssignment;
import org.vmstudio.visor.core.client.player.fbt.FbtTrackerCalibration;
import org.vmstudio.visor.core.client.player.fbt.FbtTrackerRole;
import org.vmstudio.visor.core.client.settings.VROptionWidgetType;
import org.vmstudio.visor.core.client.utils.LangHelper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

/**
 * Page that calibrates the FBT body trackers: the user stands in a T-pose,
 * the tracker and HMD poses are sampled, and per-tracker offsets are solved
 * against a standard body model scaled to the user's height.
 */
public class VRSettingsFbtCalibration extends VROptionsSet {

    private static final String LANG = "visor.options.vr_body.fbt.calibration.";

    private static final int PANEL_X = 58;
    private static final int PANEL_W = 140;
    private static final int GAP = 2;
    private static final int ROW_H = 10;
    private static final int PANEL_CENTER_X = PANEL_X + PANEL_W / 2;
    private static final int BUTTON_W = 60;

    private static final long COUNTDOWN_MS = 5000L;
    private static final long SAMPLE_MS = 700L;

    private enum Phase {
        IDLE,
        COUNTDOWN,
        SAMPLING,
        DONE
    }

    private final List<AbstractWidget> widgets = new ArrayList<>();
    private ButtonImaged calibrateButton;
    private ButtonImaged cancelButton;
    private ButtonImaged clearButton;

    private Phase phase = Phase.IDLE;
    private long phaseEndMs;
    private @Nullable String statusKey;
    private @Nullable String statusArg;

    //sampling state, reused between runs
    private final EnumMap<FbtTrackerRole, FbtTrackerCalibration.Sample> roleSamples =
            new EnumMap<>(FbtTrackerRole.class);
    private final FbtTrackerCalibration.Sample hmdSample = new FbtTrackerCalibration.Sample();
    private final FbtTrackerCalibration.Sample ctrlLeftSample = new FbtTrackerCalibration.Sample();
    private final FbtTrackerCalibration.Sample ctrlRightSample = new FbtTrackerCalibration.Sample();
    private final Map<VRBodyPartType, AtumVRTracker> sampleAssignment = new EnumMap<>(VRBodyPartType.class);
    private final Set<AtumVRTracker> sampleAssignmentUsed = new HashSet<>();


    public VRSettingsFbtCalibration(@NotNull VRSettingsScreen screen,
                                    @Nullable VROptionsSet previousOptions,
                                    @NotNull Runnable onWidgetsChanged) {
        super(screen, previousOptions, onWidgetsChanged);
    }

    @Override
    protected VROptionWidgetType[] getOptionTypes() {
        return null;
    }

    @Override
    protected OptionWidgetEntry[] getOptionEntries() {
        return null;
    }

    @Override
    protected boolean canLoadDefaults() {
        return false;
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> initWidgets() {
        widgets.clear();
        phase = Phase.IDLE;
        statusKey = null;

        calibrateButton = new ButtonImaged(
                styledButton(rowStartX(PANEL_W), 64, PANEL_W)
                        .setText(calibrateLabel()),
                (it) -> startCalibration()
        );
        widgets.add(calibrateButton);

        int rowX = rowStartX(BUTTON_W, BUTTON_W);
        cancelButton = new ButtonImaged(
                styledButton(rowX, 78, BUTTON_W)
                        .setText(Component.literal(LangHelper.getText(LANG + "cancel.button"))),
                (it) -> cancel()
        );
        widgets.add(cancelButton);

        clearButton = new ButtonImaged(
                styledButton(rowX + BUTTON_W + GAP, 78, BUTTON_W)
                        .setText(Component.literal(LangHelper.getText(LANG + "clear.button"))),
                (it) -> clearCalibration()
        );
        widgets.add(clearButton);
        updateButtons();

        return getWidgets();
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> getWidgets() {
        List<T> list = new ArrayList<>();
        for (AbstractWidget widget : widgets) {
            list.add((T) widget);
        }
        return list;
    }

    @Override
    public void onTick() {
        long now = Util.getMillis();
        if (phase == Phase.COUNTDOWN) {
            if (now >= phaseEndMs) {
                beginSampling();
            }
        } else if (phase == Phase.SAMPLING) {
            collectSample();
            if (now >= phaseEndMs) {
                finishSampling();
            }
        }
        updateButtons();
    }

    @Override
    public void onPostRender(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        var scaleHelper = getScreen().getScaleHelper();
        float textScale = VRClientSettings.getSettingsTextScale();
        renderText(guiGraphics, scaleHelper,
                LangHelper.getText(LANG + "title"), PANEL_X, 30, PANEL_W, true, -1f);
        int y = 44;
        for (String line : LangHelper.getText(LANG + "instructions").split("\n")) {
            renderText(guiGraphics, scaleHelper, line, PANEL_X, y, PANEL_W, false, textScale);
            y += ROW_H;
        }
        if (statusKey != null) {
            renderText(guiGraphics, scaleHelper, statusText(), PANEL_X, 92, PANEL_W, false, textScale);
        }
    }

    private @NotNull String statusText() {
        return statusArg == null
                ? LangHelper.getText(statusKey)
                : LangHelper.getText(statusKey, statusArg);
    }


    private void startCalibration() {
        if (phase == Phase.COUNTDOWN || phase == Phase.SAMPLING) {
            return;
        }
        phase = Phase.COUNTDOWN;
        phaseEndMs = Util.getMillis() + COUNTDOWN_MS;
        statusKey = null;
        statusArg = null;
        updateButtons();
    }

    private void cancel() {
        if (phase == Phase.COUNTDOWN || phase == Phase.SAMPLING) {
            phase = Phase.IDLE;
            updateButtons();
        }
    }

    private void clearCalibration() {
        if (!FbtTrackerCalibration.hasAnyCalibration()) {
            return;
        }
        FbtTrackerCalibration.clearAll();
        ClientContext.settingsManager.saveOptions();
        phase = Phase.IDLE;
        statusKey = LANG + "status.cleared";
        statusArg = null;
        updateButtons();
    }

    private void beginSampling() {
        resetSamples();
        phase = Phase.SAMPLING;
        phaseEndMs = Util.getMillis() + SAMPLE_MS;
    }

    private void resetSamples() {
        for (FbtTrackerCalibration.Sample sample : roleSamples.values()) {
            sample.reset();
        }
        hmdSample.reset();
        ctrlLeftSample.reset();
        ctrlRightSample.reset();
    }

    private void collectSample() {
        AtumVRDeviceHMD hmd = ClientContext.inputProvider.getDevice(
                AtumVRDeviceHMD.ID, AtumVRDeviceHMD.class
        );
        if (hmd != null && hmd.isActive()) {
            var pose = hmd.getPose();
            hmdSample.add(pose.position(), pose.orientation());
        }
        sampleController(AtumVRDeviceController.ID_LEFT, ctrlLeftSample);
        sampleController(AtumVRDeviceController.ID_RIGHT, ctrlRightSample);

        Collection<? extends AtumVRTracker> trackers = ClientContext.inputProvider.getTrackers();
        FbtTrackerAssignment.resolve(trackers, sampleAssignment, sampleAssignmentUsed);
        for (VRBodyPartType part : VRBodyPartType.values()) {
            FbtTrackerRole role = FbtTrackerRole.fromPart(part);
            if (role == null) {
                continue;
            }
            AtumVRTracker tracker = sampleAssignment.get(part);
            if (tracker == null || !tracker.isActive()) {
                continue;
            }
            var pose = tracker.getPose();
            roleSamples.computeIfAbsent(role, r -> new FbtTrackerCalibration.Sample())
                    .add(pose.position(), pose.orientation());
        }
    }

    private void sampleController(@NotNull String deviceId,
                                  @NotNull FbtTrackerCalibration.Sample sample) {
        AtumVRDeviceController controller = ClientContext.inputProvider.getDevice(
                deviceId, AtumVRDeviceController.class
        );
        if (controller == null || !controller.isActive()) {
            return;
        }
        var pose = controller.isGripActive() ? controller.getGripPose() : controller.getPose();
        sample.add(pose.position(), pose.orientation());
    }

    private void finishSampling() {
        phase = Phase.DONE;
        int calibrated = FbtTrackerCalibration.calibrate(
                roleSamples, hmdSample, ctrlLeftSample, ctrlRightSample
        );
        statusArg = null;
        if (calibrated < 0) {
            statusKey = LANG + "status.no_hmd";
        } else if (calibrated == 0) {
            statusKey = LANG + "status.no_trackers";
        } else {
            ClientContext.settingsManager.saveOptions();
            statusKey = LANG + "status.done";
            statusArg = String.valueOf(calibrated);
        }
        updateButtons();
    }

    private @NotNull Component calibrateLabel() {
        String key = switch (phase) {
            case COUNTDOWN -> LANG + "calibrate.button.countdown";
            case SAMPLING -> LANG + "calibrate.button.sampling";
            case DONE -> LANG + "calibrate.button.done";
            case IDLE -> LANG + "calibrate.button";
        };
        if (phase != Phase.COUNTDOWN) {
            return Component.literal(LangHelper.getText(key));
        }
        int secondsLeft = (int) Math.max(1, Math.ceil((phaseEndMs - Util.getMillis()) / 1000.0f));
        return Component.literal(LangHelper.getText(key, String.valueOf(secondsLeft)));
    }


    private void updateButtons() {
        if (calibrateButton != null) {
            calibrateButton.setMessage(calibrateLabel());
        }
        if (cancelButton != null) {
            cancelButton.active = phase == Phase.COUNTDOWN || phase == Phase.SAMPLING;
        }
        if (clearButton != null) {
            clearButton.active = phase != Phase.COUNTDOWN && phase != Phase.SAMPLING
                    && FbtTrackerCalibration.hasAnyCalibration();
        }
    }

    private void renderText(@NotNull GuiGraphicsExtractor guiGraphics,
                            @NotNull GuiScaleHelper scaleHelper,
                            @NotNull String text,
                            int x, int y, int width, boolean center,
                            float maxScale) {
        if (maxScale <= 0f) {
            GuiHelper.renderScalableText(
                    guiGraphics,
                    MC.font,
                    text,
                    AtumColor.WHITE.asInt(),
                    scaleHelper.scaledX(x), scaleHelper.scaledY(y),
                    scaleHelper.scaledSize(width), scaleHelper.scaledSize(ROW_H),
                    center
            );
        } else {
            GuiHelper.renderScalableText(
                    guiGraphics,
                    MC.font,
                    text,
                    AtumColor.WHITE.asInt(),
                    scaleHelper.scaledX(x), scaleHelper.scaledY(y),
                    scaleHelper.scaledSize(width), scaleHelper.scaledSize(ROW_H),
                    maxScale,
                    center
            );
        }
    }

    private WidgetInfoButtonImaged styledButton(int x, int y, int width) {
        var scale = getScreen().getScaleHelper();
        return new WidgetInfoButtonImaged()
                .pos(scale.scaledX(x), scale.scaledY(y))
                .size(scale.scaledSize(width), scale.scaledSize(ROW_H))
                .setTextScale(VRClientSettings.getSettingsTextScale())
                .setDynamicTextScale(true)
                .setDynamicTextMaxScale(VRClientSettings.getSettingsTextScale())
                .setTexture(OptionTextures.GRAY_TEXTURE)
                .setHighlightEnabled(true)
                .setHighlightHovered(OptionTextures.HOVERED_HIGHLIGHT)
                .setHighlightSelected(OptionTextures.SELECTED_HIGHLIGHT);
    }

    private static int rowStartX(int... widths) {
        int total = GAP * (widths.length - 1);
        for (int w : widths) {
            total += w;
        }
        return PANEL_CENTER_X - total / 2;
    }
}
