package org.vmstudio.visor.core.client.gui.screens.settings.categories;

import me.phoenixra.atumvr.api.input.tracker.AtumVRTracker;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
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

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

/**
 * Page that lets the user assign body trackers to body roles.
 * <p>
 *     Each row shows a role label and a button with the current selection.
 *     Pressing the button opens a single-column list of all connected trackers for that role.
 * </p>
 */
public class VRSettingsFbtTrackerRoles extends VROptionsSet {

    private static final int PANEL_X = 58;
    private static final int PANEL_W = 140;
    private static final int GAP = 2;
    private static final int LABEL_W = 70;
    private static final int BUTTON_W = PANEL_W - LABEL_W - GAP;
    private static final int ROW_START_Y = 42;
    private static final int ROW_H = 10;

    private final @NotNull List<AbstractWidget> widgets = new ArrayList<>();

    public VRSettingsFbtTrackerRoles(@NotNull VRSettingsScreen screen,
                                     @Nullable VROptionsSet previousOptions,
                                     @NotNull Runnable onWidgetsChanged) {
        super(screen, previousOptions, onWidgetsChanged);
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> initWidgets() {
        widgets.clear();
        List<AtumVRTracker> trackers = VRSettingsFbtTrackerRole.currentTrackers();
        int x = PANEL_X + LABEL_W + GAP;
        FbtTrackerRole[] roles = FbtTrackerRole.values();
        for (int i = 0; i < roles.length; i++) {
            widgets.add(selectionButton(roles[i], trackers, x, ROW_START_Y + i * ROW_H));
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
                Component.translatable("visor.options.vr_body.fbt.tracker_roles.title").getString(),
                AtumColor.WHITE.asInt(),
                scaleHelper.scaledX(PANEL_X), scaleHelper.scaledY(30),
                scaleHelper.scaledSize(PANEL_W), scaleHelper.scaledSize(ROW_H),
                true
        );
        int y = ROW_START_Y;
        for (FbtTrackerRole role : FbtTrackerRole.values()) {
            GuiHelper.renderScalableText(
                    guiGraphics,
                    MC.font,
                    Component.translatable(role.langKey()).getString(),
                    AtumColor.WHITE.asInt(),
                    scaleHelper.scaledX(PANEL_X), scaleHelper.scaledY(y),
                    scaleHelper.scaledSize(LABEL_W), scaleHelper.scaledSize(ROW_H),
                    VRClientSettings.getSettingsTextScale(),
                    false
            );
            y += ROW_H;
        }
    }

    private ButtonImaged selectionButton(@NotNull FbtTrackerRole role,
                                         @NotNull List<AtumVRTracker> trackers, int x, int y) {
        String saved = role.getSavedSelection();
        AtumVRTracker selectedTracker = null;
        for (AtumVRTracker tracker : trackers) {
            if (FbtTrackerRole.matchesStableId(tracker, saved)) {
                selectedTracker = tracker;
                break;
            }
        }
        ButtonImaged button = new ButtonImaged(
                styledButton(x, y, BUTTON_W)
                        .setTextColor(AtumColor.WHITE)
                        .setTooltip(selectionTooltip(saved, selectedTracker))
                        .setText(Component.literal(selectionText(saved, selectedTracker))),
                (it) -> {
                    getScreen().switchOptions(
                            new VRSettingsFbtTrackerRole(getScreen(), this, role, onWidgetsChanged)
                    );
                }
        );
        button.active = true;
        return button;
    }

    @NotNull
    private String selectionText(@NotNull String saved, @Nullable AtumVRTracker selectedTracker) {
        if (saved.equals(FbtTrackerRole.AUTO)) {
            return LangHelper.getText("visor.options.vr_body.fbt.tracker_role.auto");
        }
        if (saved.equals(FbtTrackerRole.NONE)) {
            return LangHelper.getText("visor.options.vr_body.fbt.tracker_role.none");
        }
        // explicit selection: show the tracker name, or the saved id if offline
        return selectedTracker != null ? selectedTracker.getName() : saved;
    }

    @Nullable
    private Tooltip selectionTooltip(@NotNull String saved, @Nullable AtumVRTracker selectedTracker) {
        if (selectedTracker != null) {
            return VRSettingsFbtTrackerRole.trackerTooltip(selectedTracker);
        }
        return saved.equals(FbtTrackerRole.AUTO) || saved.equals(FbtTrackerRole.NONE)
                ? null
                : Tooltip.create(Component.literal(LangHelper.getText(
                        "visor.options.vr_body.fbt.tracker_role.offline.tooltip")));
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
}
