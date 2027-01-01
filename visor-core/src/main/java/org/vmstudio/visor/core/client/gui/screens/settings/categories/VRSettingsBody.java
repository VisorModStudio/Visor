package org.vmstudio.visor.core.client.gui.screens.settings.categories;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.vmstudio.visor.api.client.settings.VROptionCategory;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.gui.overlays.builtin.itempose.VROverlayItemPose;
import org.vmstudio.visor.core.client.gui.screens.settings.OptionWidgetEntry;
import org.vmstudio.visor.core.client.gui.screens.settings.OptionWidgetPosition;
import org.vmstudio.visor.core.client.gui.screens.settings.VROptionsSet;
import org.vmstudio.visor.core.client.gui.screens.settings.VRSettingsScreen;
import org.vmstudio.visor.core.client.settings.VROptionWidgetType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class VRSettingsBody extends VROptionsSet {

    public VRSettingsBody(@NotNull VRSettingsScreen screen,
                          @Nullable VROptionsSet previousOptions,
                          @NotNull Runnable onWidgetsChanged) {
        super(screen, previousOptions, onWidgetsChanged);
    }

    @Override
    protected VROptionWidgetType[] getOptionTypes() {
        return VROptionWidgetType.byCategory(VROptionCategory.VR_BODY)
                .toArray(new VROptionWidgetType[0]);
    }

    @Override
    protected OptionWidgetEntry[] getOptionEntries() {
        return new OptionWidgetEntry[]{
                new OptionWidgetEntry(
                        this,
                        new VRSettingsBodySelect(getScreen(), this, onWidgetsChanged),
                        OptionWidgetPosition.LEFT,
                        0,
                        "visor.options.vr_body.select.button"
                ),
                new OptionWidgetEntry(
                        this,
                        new VRSettingsBodyHeight(getScreen(), this, onWidgetsChanged),
                        OptionWidgetPosition.RIGHT,
                        0,
                        "visor.options.vr_body.height.button"
                ),
                new OptionWidgetEntry(
                        this,
                        this::openItemPoses,
                        OptionWidgetPosition.LEFT,
                        1,
                        "visor.options.vr_body.item_poses.button"
                ).setActive(MC.player != null && VisorState.get().isActive())
                        .setTooltip(Tooltip.create(Component.translatable("visor.options.vr_body.item_poses.tooltip")))
        };
    }

    private void openItemPoses() {
        ClientContext.settingsManager.saveOptions();
        McMinecraftClient.setScreen(null);
        ClientContext.overlayManager.getOverlay(VROverlayItemPose.ID).setEnabled(true);
    }
}
