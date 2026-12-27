package org.vmstudio.visor.core.client.gui.screens.settings.categories;

import me.phoenixra.atumvr.api.input.profile.tracker.ViveTrackerRole;
import me.phoenixra.atumvr.api.input.tracker.AtumVRTracker;
import me.phoenixra.atumvr.api.input.tracker.AtumVRViveTracker;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.screens.settings.OptionWidgetEntry;
import org.vmstudio.visor.core.client.gui.screens.settings.VROptionsSet;
import org.vmstudio.visor.core.client.gui.screens.settings.VRSettingsScreen;
import org.vmstudio.visor.core.client.settings.VROptionWidgetType;
import org.vmstudio.visor.core.client.utils.LangHelper;
import org.vmstudio.visor.core.client.player.fbt.FbtTrackerRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

/**
 * Page that lets the user pick which tracker drives a single body tracker role.
 * <p>
 *     Renders a single-column list of buttons: Auto, None, then every connected
 *     tracker (a disconnected explicitly saved tracker stays listed as well).
 * </p>
 */
public class VRSettingsFbtTrackerRole extends VROptionsSet {

    private static final int PANEL_X = 58;
    private static final int PANEL_W = 140;
    private static final int GAP = 2;
    private static final int ROW_START_Y = 42;
    private static final int ROW_H = 10;

    private final @NotNull FbtTrackerRole role;
    private final @NotNull List<AbstractWidget> widgets = new ArrayList<>();

    public VRSettingsFbtTrackerRole(@NotNull VRSettingsScreen screen,
                                    @Nullable VROptionsSet previousOptions,
                                    @NotNull FbtTrackerRole role,
                                    @NotNull Runnable onWidgetsChanged) {
        super(screen, previousOptions, onWidgetsChanged);
        this.role = role;
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> initWidgets() {
        widgets.clear();
        String saved = role.getSavedSelection();
        List<AtumVRTracker> trackers = currentTrackers();
        int x = rowStartX(PANEL_W);
        int y = ROW_START_Y;

        widgets.add(optionButton(
                Component.literal(LangHelper.getText("visor.options.vr_body.fbt.tracker_role.auto")),
                x, y, FbtTrackerRole.AUTO, null));
        y += ROW_H;
        widgets.add(optionButton(
                Component.literal(LangHelper.getText("visor.options.vr_body.fbt.tracker_role.none")),
                x, y, FbtTrackerRole.NONE, null));
        y += ROW_H;
        for (AtumVRTracker tracker : trackers) {
            widgets.add(optionButton(
                    Component.literal(tracker.getName()),
                    x, y, FbtTrackerRole.stableId(tracker), trackerTooltip(tracker)));
            y += ROW_H;
        }
        if (isExplicitSelection(saved) && trackers.stream()
                .noneMatch(tracker -> FbtTrackerRole.matchesStableId(tracker, saved))) {
            widgets.add(optionButton(
                    Component.literal(saved),
                    x, y, saved,
                    Tooltip.create(Component.literal(
                            LangHelper.getText("visor.options.vr_body.fbt.tracker_role.offline.tooltip")
                    ))));
        }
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
    @NotNull
    protected VROptionWidgetType[] getOptionTypes() {
        return null;
    }

    @Override
    @NotNull
    protected OptionWidgetEntry[] getOptionEntries() {
        return null;
    }

    @Override
    protected boolean canLoadDefaults() {
        return false;
    }

    @Override
    public void onPostRender(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        var scaleHelper = getScreen().getScaleHelper();
        GuiHelper.renderScalableText(
                guiGraphics,
                MC.font,
                Component.translatable(role.langKey()).getString(),
                AtumColor.WHITE.asInt(),
                scaleHelper.scaledX(PANEL_X), scaleHelper.scaledY(30),
                scaleHelper.scaledSize(PANEL_W), scaleHelper.scaledSize(ROW_H),
                true
        );
    }

    private ButtonImaged optionButton(@NotNull Component text, int x, int y,
                                      @NotNull String value, @Nullable Tooltip tooltip) {
        ButtonImaged button = new ButtonImaged(
                styledButton(x, y, PANEL_W)
                        .setTextColor(AtumColor.WHITE)
                        .setTooltip(tooltip)
                        .setText(text),
                (it) -> {
                    selectTracker(value);
                }
        );
        button.active = true;
        button.setSelected(role.getSavedSelection().equals(value));
        return button;
    }

    private void selectTracker(@NotNull String value) {
        role.setSavedSelection(value);
        if (isExplicitSelection(value)) {
            for (FbtTrackerRole other : FbtTrackerRole.values()) {
                if (other != role && other.getSavedSelection().equals(value)) {
                    other.setSavedSelection(FbtTrackerRole.AUTO);
                }
            }
        }
        ClientContext.settingsManager.saveOptions();
        previousOptions();
    }

    @NotNull
    static List<AtumVRTracker> currentTrackers() {
        try {
            if (ClientContext.inputProvider == null) {
                return List.of();
            }
            List<AtumVRTracker> trackers = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            for (AtumVRTracker tracker : ClientContext.inputProvider.getTrackers()) {
                if (seen.add(FbtTrackerRole.stableId(tracker))) {
                    trackers.add(tracker);
                }
            }
            return trackers;
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private static boolean isExplicitSelection(@NotNull String selection) {
        return !selection.equals(FbtTrackerRole.AUTO)
                && !selection.equals(FbtTrackerRole.NONE);
    }

    @NotNull
    static Tooltip trackerTooltip(@NotNull AtumVRTracker tracker) {
        String type = tracker instanceof AtumVRViveTracker
                ? LangHelper.getText("visor.options.vr_body.fbt.tracker_role.tooltip.vive")
                : LangHelper.getText("visor.options.vr_body.fbt.tracker_role.tooltip.generic");
        StringBuilder text = new StringBuilder(LangHelper.getText(
                "visor.options.vr_body.fbt.tracker_role.tooltip.type", type));
        if (tracker instanceof AtumVRViveTracker viveTracker) {
            String role = viveRoleText(viveTracker.getRole());
            if (!role.isEmpty()) {
                text.append('\n').append(LangHelper.getText(
                        "visor.options.vr_body.fbt.tracker_role.tooltip.role", role));
            }
        }
        if (!tracker.getSerial().isEmpty()) {
            text.append('\n').append(LangHelper.getText(
                    "visor.options.vr_body.fbt.tracker_role.tooltip.serial", tracker.getSerial()));
        }
        return Tooltip.create(Component.literal(text.toString()));
    }

    @NotNull
    private static String viveRoleText(@NotNull ViveTrackerRole viveRole) {
        for (FbtTrackerRole r : FbtTrackerRole.values()) {
            if (r.getJoint() == viveRole.getBodyJoint()) {
                return LangHelper.getText(r.langKey());
            }
        }
        return "";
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

    private int rowStartX(int... widths) {
        int total = 0;
        for (int width : widths) {
            total += width + GAP;
        }
        total -= GAP;
        return PANEL_X + (PANEL_W - total) / 2;
    }
}
