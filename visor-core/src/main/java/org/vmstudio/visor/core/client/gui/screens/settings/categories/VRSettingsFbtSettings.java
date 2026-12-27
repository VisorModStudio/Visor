package org.vmstudio.visor.core.client.gui.screens.settings.categories;

import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.client.settings.enums.FBTMode;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.screens.settings.OptionWidgetEntry;
import org.vmstudio.visor.core.client.gui.screens.settings.VROptionsSet;
import org.vmstudio.visor.core.client.gui.screens.settings.VRSettingsScreen;
import org.vmstudio.visor.core.client.settings.VROptionWidgetType;
import org.vmstudio.visor.core.client.utils.LangHelper;

import java.util.ArrayList;
import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;


public class VRSettingsFbtSettings extends VROptionsSet {

    private static final int PANEL_X = 58;
    private static final int PANEL_W = 140;
    private static final int ROW_H = 10;
    private static final int PANEL_CENTER_X = PANEL_X + PANEL_W / 2;
    private static final int GAP = 2;
    private static final int BUTTON_W = 60;

    private static final AtumColor INACTIVE_TEXT = AtumColor.immutable(110, 110, 110, 255);

    private final List<AbstractWidget> widgets = new ArrayList<>();


    public VRSettingsFbtSettings(@NotNull VRSettingsScreen screen,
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

        FBTMode effectiveMode = VRClientSettings.resolveFbtMode();
        boolean switchable = isFbtModeSwitchable(effectiveMode);
        FBTMode displayedMode = effectiveMode != null
                ? effectiveMode
                : VRClientSettings.getFbtMode();

        int rowX = rowStartX(BUTTON_W, BUTTON_W);
        widgets.add(optionButton(VROptionWidgetType.FBT, rowX, 46, BUTTON_W, true, false));
        widgets.add(optionButton(
                VROptionWidgetType.FBT_MODE,
                rowX + BUTTON_W + GAP, 46, BUTTON_W,
                switchable, false,
                switchable ? null : displayedMode
        ));

        if (effectiveMode == FBTMode.TRACKER) {
            widgets.add(trackerRolesButton());
            widgets.add(calibrateButton());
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
    public void onPostRender(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        var scaleHelper = getScreen().getScaleHelper();
        GuiHelper.renderScalableText(
                guiGraphics,
                MC.font,
                Component.translatable("visor.options.vr_body.fbt_settings.title").getString(),
                AtumColor.WHITE.asInt(),
                scaleHelper.scaledX(90), scaleHelper.scaledY(30),
                scaleHelper.scaledSize(74), scaleHelper.scaledSize(10),
                true
        );
    }


    private static boolean isFbtModeSwitchable(@Nullable FBTMode effectiveMode) {
        if (effectiveMode == null) {
            return false;
        }
        FBTMode other = effectiveMode == FBTMode.TRACKER ? FBTMode.SKELETON : FBTMode.TRACKER;
        return VRClientSettings.isFbtModeSupported(other);
    }

    private ButtonImaged optionButton(VROptionWidgetType type, int x, int y, int width,
                                      boolean active, boolean valueOnly) {
        return optionButton(type, x, y, width, active, valueOnly, null);
    }

    private ButtonImaged optionButton(VROptionWidgetType type, int x, int y, int width,
                                      boolean active, boolean valueOnly,
                                      @Nullable Object valueOverride) {
        var manager = ClientContext.settingsManager;
        ButtonImaged button = new ButtonImaged(
                styledButton(x, y, width)
                        .setTextColor(active ? AtumColor.WHITE : INACTIVE_TEXT)
                        .setTooltip(tooltip(type.getKey()))
                        .setText(Component.literal(
                                manager.getOptionButtonName(type, valueOnly, valueOverride)
                        )),
                (it) -> {
                    manager.nextOptionValue(type.getKey());
                    reinit();
                }
        );
        button.active = active;
        return button;
    }

    private ButtonImaged trackerRolesButton() {
        ButtonImaged button = new ButtonImaged(
                styledButton(rowStartX(PANEL_W), 60, PANEL_W)
                        .setTextColor(VRClientSettings.isFbtEnabled() ? AtumColor.WHITE : INACTIVE_TEXT)
                        .setTooltip(tooltip("vr_body.fbt_settings.tracker_roles.button"))
                        .setText(Component.literal(
                                LangHelper.getText("visor.options.vr_body.fbt_settings.tracker_roles.button")
                        )),
                (it) -> {
                    if (!VRClientSettings.isFbtEnabled()) {
                        return;
                    }
                    ClientContext.settingsManager.saveOptions();
                    getScreen().switchOptions(
                            new VRSettingsFbtTrackerRoles(getScreen(), this, onWidgetsChanged)
                    );
                }
        );
        button.active = VRClientSettings.isFbtEnabled();
        return button;
    }


    private ButtonImaged calibrateButton() {
        ButtonImaged button = new ButtonImaged(
                styledButton(rowStartX(PANEL_W), 74, PANEL_W)
                        .setTextColor(VRClientSettings.isFbtEnabled() ? AtumColor.WHITE : INACTIVE_TEXT)
                        .setTooltip(tooltip("vr_body.fbt_settings.calibrate.button"))
                        .setText(Component.literal(
                                LangHelper.getText("visor.options.vr_body.fbt_settings.calibrate.button")
                        )),
                (it) -> {
                    if (!VRClientSettings.isFbtEnabled()) {
                        return;
                    }
                    ClientContext.settingsManager.saveOptions();
                    getScreen().switchOptions(
                            new VRSettingsFbtCalibration(getScreen(), this, onWidgetsChanged)
                    );
                }
        );
        button.active = VRClientSettings.isFbtEnabled();
        return button;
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

    @Nullable
    private static Tooltip tooltip(String optionKey) {
        String lang = "visor.options." + optionKey + ".tooltip";
        if (!LangHelper.existsLangKey(lang)) {
            return null;
        }
        return Tooltip.create(Component.literal(
                LangHelper.getText(lang).replace("\n", "§r\n")
        ));
    }

    private static int rowStartX(int... widths) {
        int total = GAP * (widths.length - 1);
        for (int w : widths) {
            total += w;
        }
        return PANEL_CENTER_X - total / 2;
    }
}
