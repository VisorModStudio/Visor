package org.vmstudio.visor.core.client.gui.overlays.builtin.settings;

import org.joml.Matrix4fc;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import lombok.Getter;
import lombok.Setter;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.player.pose.PoseAnchor;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.overlays.VROverlay;
import org.vmstudio.visor.api.client.gui.overlays.VROverlayHelper;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.sets.FilterListBinaryWidgetSet;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.common.addon.component.ComponentPriority;
import org.vmstudio.visor.api.common.eventbus.listener.VREventListener;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.overlays.builtin.settings.widgets.CreateOverlayWidgetSet;
import org.vmstudio.visor.core.client.gui.overlays.builtin.settings.widgets.OverlaysWidgetSet;
import org.vmstudio.visor.api.client.gui.widgets.sets.WidgetSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class VROverlaySettings extends VROverlayScreen
        implements VREventListener {
    public static final String ID = "settings";

    public static final AtumColor TEXT_COLOR = AtumColor.WHITE.blend(AtumColor.BLACK, 0.2f);
    public static final AtumColor ID_TEXT_COLOR = TEXT_COLOR.blend(AtumColor.BLACK, 0.3f);

    public static final Component TEXT_FIND = Component.translatable("visor.overlay.options.overlays.find");

    private static final Identifier BACKGROUND_OVERLAYS = McIdentifier.create(
            "visor:textures/gui/overlays/settings/bg_main_1.png"
    );
    private static final Identifier BACKGROUND_CREATE = McIdentifier.create(
            "visor:textures/gui/overlays/settings/bg_main_2.png"
    );

    private static final Identifier BACKGROUND_EXTRA = McIdentifier.create(
            "visor:textures/gui/overlays/settings/bg_main_extra_1.png"
    );
    private static final Identifier BACKGROUND_EXTRA_EXTENDED = McIdentifier.create(
            "visor:textures/gui/overlays/settings/bg_main_extra_2.png"
    );

    private static final int BACKGROUND_WIDTH = 256;
    private static final int BACKGROUND_HEIGHT = 256;


    private static final Component TITLE_CREATE_OVERLAY
            = Component.translatable("visor.overlay.options.overlays.create_overlay");
    private static final Component TITLE_OVERLAYS
            = Component.translatable("visor.overlay.options.overlays");


    private final Vector3f posOffset = new Vector3f(0, 0, -0.75f);
    private final Vector3f rotationOffset = new Vector3f(0, 0, 0);

    private Vector3fc relativePosition = null;
    private Matrix4f relativeRotation = null;

    @Getter
    private SettingsTab settingsTab = SettingsTab.OVERLAYS;
    @Getter
    private WidgetSet widgetSet;

    @Getter
    @Setter
    private boolean backgroundExtended = false;


    @Getter
    private int menuBoundsX, menuBoundsY, menuBoundsWidth, menuBoundsHeight;

    @Getter
    @Setter
    private int cursorBoundsOffsetX, cursorBoundsOffsetY,
            cursorBoundsOffsetWidth, cursorBoundsOffsetHeight;

    private ButtonImaged tabButton;
    private ButtonImaged closeButton;
    private ButtonImaged dragButton;


    private final OverlaysWidgetSet overlaysWidgetSet;
    private final CreateOverlayWidgetSet createOverlayWidgetSet;

    public VROverlaySettings(@NotNull VisorAddon owner,
                             @NotNull String id) {
        super(owner, id, ComponentPriority.NORMAL, 0.6f);
        VisorAPI.eventBus().registerListener(owner, this);
        overlaysWidgetSet = new OverlaysWidgetSet(
                this, this::repopulateWidgets
        );
        createOverlayWidgetSet = new CreateOverlayWidgetSet(
                this, this::repopulateWidgets
        );
    }





    @Override
    protected void init() {
        clearWidgets();
        setDragged(false);
        backgroundExtended = false;

        menuBoundsX = (width - BACKGROUND_WIDTH + 10) / 2;
        menuBoundsY = (height - BACKGROUND_HEIGHT) / 2;

        menuBoundsWidth = BACKGROUND_WIDTH + 10;
        menuBoundsHeight = BACKGROUND_HEIGHT;

        updateCursorEdges();

        //TAB BUTTON
        var tabTexture = settingsTab == SettingsTab.OVERLAYS
                ? SettingsTextures.BUTTON_TAB_RIGHT
                : SettingsTextures.BUTTON_TAB_LEFT;
        WidgetInfoButtonImaged tabInfo = new WidgetInfoButtonImaged()
                .pos(menuBoundsX + (settingsTab == SettingsTab.OVERLAYS ? 115 : 0), menuBoundsY + 6)
                .size(115, 23)
                .setTexture(tabTexture)
                .setTextColor(TEXT_COLOR)
                .setText(settingsTab == SettingsTab.OVERLAYS
                        ? TITLE_CREATE_OVERLAY
                        : TITLE_OVERLAYS
                );

        tabButton = new ButtonImaged(
                tabInfo,
                (it) -> {
                    settingsTab.changeTab(this);
                }
        );
        this.addRenderableWidget(
                tabButton
        );

        //CLOSE BUTTON
        closeButton = new ButtonImaged(
                new WidgetInfoButtonImaged()
                        .pos(menuBoundsX + 235, menuBoundsY + 12)
                        .size(19, 19)
                        .setTexture(SettingsTextures.BUTTON_CLOSE)
                        .setTextureHovered(SettingsTextures.BUTTON_CLOSE_HOVERED),
                (it) -> setEnabled(false)
        );
        this.addRenderableWidget(
                closeButton
        );

        //DRAG BUTTON
        dragButton = new ButtonImaged(
                new WidgetInfoButtonImaged()
                        .pos(menuBoundsX + 235, menuBoundsY + 35)
                        .size(19, 19)
                        .setTexture(SettingsTextures.BUTTON_DRAG)
                        .setTextureHovered(SettingsTextures.BUTTON_DRAG_HOVERED)
                        .setTextureSelected(SettingsTextures.BUTTON_DRAG_SELECTED),
                (it) -> setDragged(true)
        );

        this.addRenderableWidget(
                dragButton
        );

        widgetSet = settingsTab.widgetSet(this);
        widgetSet.initWidgets()
                .forEach(this::addRenderableWidget);

        VROverlayOptionsMenu optionsMenu = (VROverlayOptionsMenu) ClientContext.overlayManager
                .getOverlay(VROverlayOptionsMenu.ID);
        assert optionsMenu != null;
        optionsMenu.setEnabled(false);
    }

    @Override
    public void onPreRender(GuiGraphicsExtractor guiGraphics, int pMouseX, int pMouseY, float partialTicks) {
        //MAIN BACKGROUND
        McGuiGraphics.blit(
                guiGraphics,
                settingsTab.background(),
                menuBoundsX, menuBoundsY,
                0, 0,
                256, 256,
                256, 256
        );
        //EXTRA BACKGROUND
        McGuiGraphics.blit(
                guiGraphics,
                settingsTab.backgroundExtra(this),
                menuBoundsX + 230, menuBoundsY + 6,
                0, 0,
                backgroundExtended ? 128 : 27, 245,
                backgroundExtended ? 128 : 27, 245
        );

        //WIDGET SET TITLE
        Font font = Minecraft.getInstance().font;
        Component text = settingsTab == SettingsTab.OVERLAYS
                ? TITLE_OVERLAYS
                : TITLE_CREATE_OVERLAY;
        GuiHelper.renderScalableText(
                guiGraphics,
                font,
                text.getString(),
                TEXT_COLOR.asInt(),
                menuBoundsX
                        + (settingsTab == SettingsTab.OVERLAYS ? 0 : 115),
                menuBoundsY + 6,
                115, 23,
                true
        );

        widgetSet.onPreRender(guiGraphics, pMouseX, pMouseY, partialTicks);

        updateCursorEdges();
    }

    private void updateCursorEdges() {
        cursorBoundsX = menuBoundsX + cursorBoundsOffsetX;
        cursorBoundsY = menuBoundsY + cursorBoundsOffsetY;
        cursorBoundsWidth = menuBoundsWidth + cursorBoundsOffsetWidth;
        cursorBoundsHeight = menuBoundsHeight + cursorBoundsOffsetHeight;
        if (backgroundExtended) {
            cursorBoundsWidth += 100;
        }
    }

    public void repopulateWidgets() {
        clearWidgets();
        addRenderableWidget(tabButton);
        addRenderableWidget(closeButton);
        addRenderableWidget(dragButton);
        widgetSet.getWidgets().forEach(this::addRenderableWidget);
    }

    public void setSettingsTab(SettingsTab settingsTab) {
        this.settingsTab = settingsTab;
        init();
    }

    public void setOverlaysTab(@NotNull VROverlay select) {
        this.settingsTab = SettingsTab.OVERLAYS;
        init();
        var overlayListWidget = ((OverlaysWidgetSet) widgetSet).getOverlaysList();
        var overlaysList = overlayListWidget.getList();


        var filtersWidget = (FilterListBinaryWidgetSet<String>) overlayListWidget.getFilterWidgetSet();
        //main filters
        filtersWidget.getFiltersWidgetFirst().getList()
                .changeSelectedAll(false);
        filtersWidget.getFiltersWidgetFirst().getList()
                .setSelected("has_options");
        //addon filters
        filtersWidget.getFiltersWidgetSecond().getList()
                .changeSelectedAll(true);
        var overlayEntry = overlaysList.getEntry(select.getId());
        if (overlayEntry != null) {
            overlaysList.setSelectedEntry(overlayEntry);
            overlaysList.scrollTo(overlayEntry);
        }
    }

    @Override
    protected void onPreTick() {
        if (!isInViewDistance()) {
            setEnabled(false);
        }
    }

    @Override
    protected void onTick() {
        widgetSet.onTick();
    }


    @Override
    protected void onUpdatePose(float partialTicks) {
        VROverlayHelper.applyRelativePose(
                this,
                getPose().getScale(),
                relativePosition,
                relativeRotation
        );
    }

    @Override
    protected boolean updateVisibility() {
        return true;
    }

    @Override
    public boolean supportsLight() {
        return false;
    }

    @Override
    public void onEnable() {
        VROverlayHelper.applyPose(
                this,
                PoseAnchor.HMD,
                PoseAnchor.HMD,
                getPose().getScale(),
                true,
                posOffset,
                rotationOffset
        );
        relativePosition = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM)
                .convertPositionFrom(PlayerPoseType.RENDER, getPose().getPosition());
        relativeRotation = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM)
                .convertRotationFrom(PlayerPoseType.RENDER, getPose().getRotation());
    }

    @Override
    public void onDisable() {
        VROverlayOptionsMenu optionsMenu = (VROverlayOptionsMenu) ClientContext.overlayManager
                .getOverlay(VROverlayOptionsMenu.ID);
        assert optionsMenu != null;
        optionsMenu.setEnabled(false);
        setDragged(false);
        settingsTab = SettingsTab.OVERLAYS;

    }

    @Override
    public boolean mcMouseClicked(double mouseX, double mouseY, int buttonType, int modifiers, boolean doubleClick) {
        if (getForcedAnchor() != null) {
            setDragged(false);
            return true;
        }

        VROverlayDemo demo = (VROverlayDemo) ClientContext.overlayManager
                .getOverlay(VROverlayDemo.ID);
        if (demo != null && demo.getMovingByAnchor() != null) {
            return true;
        }

        return super.mcMouseClicked(mouseX, mouseY, buttonType, modifiers, doubleClick);
    }

    @Override
    public boolean mcMouseReleased(double mouseX, double mouseY, int buttonType, int modifiers) {
        if (getForcedAnchor() != null) {
            setDragged(false);
            return true;
        }
        return super.mcMouseReleased(mouseX, mouseY, buttonType, modifiers);
    }

    @Override
    public void setForcedAnchor(@Nullable PoseAnchor forcedAnchor,
                                @Nullable Vector3fc positionOffset,
                                @Nullable Matrix4fc rotationOffset) {
        if(getForcedAnchor() != null && forcedAnchor == null){
            relativePosition = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM)
                    .convertPositionFrom(PlayerPoseType.RENDER, getPose().getPosition());
            relativeRotation = ClientContext.localPlayer.getPoseData(PlayerPoseType.ROOM)
                    .convertRotationFrom(PlayerPoseType.RENDER, getPose().getRotation());
        }
        super.setForcedAnchor(forcedAnchor, positionOffset, rotationOffset);
    }

    private void setDragged(boolean flag) {
        if (dragButton != null) {
            dragButton.setSelected(flag);
        }
        if (!flag && getForcedAnchor() != null) {
            if (ClientContext.cursorHandler.getForceFocused() == this) {
                ClientContext.cursorHandler.setForceFocused(
                        null
                );
            }
            setForcedAnchor(null);
        } else if (flag) {
            ClientContext.cursorHandler.setForceFocused(
                    this
            );
            PoseAnchor anchor = ClientContext.cursorHandler
                    .getCursorHand() == HandType.MAIN
                    ? PoseAnchor.MAIN_HAND
                    : PoseAnchor.OFFHAND;
            setForcedAnchor(anchor);
        }
    }



    @Override
    public @NotNull Component getName() {
        return Component.translatable("visor.overlay.%s.name".formatted(getId()));
    }

    @Override
    public @NotNull Component getDescription() {
        return Component.translatable("visor.overlay.%s.description".formatted(getId()));
    }

    public enum SettingsTab {
        OVERLAYS,
        CREATE_OVERLAY;

        public WidgetSet widgetSet(VROverlaySettings settings) {
            return this == OVERLAYS
                    ? settings.overlaysWidgetSet
                    : settings.createOverlayWidgetSet;
        }

        private Identifier background() {
            return this == OVERLAYS ? BACKGROUND_OVERLAYS : BACKGROUND_CREATE;
        }

        private Identifier backgroundExtra(VROverlaySettings settings) {
            return this == OVERLAYS ? BACKGROUND_EXTRA
                    : settings.isBackgroundExtended()
                    ? BACKGROUND_EXTRA_EXTENDED
                    : BACKGROUND_EXTRA;
        }

        private void changeTab(VROverlaySettings settings) {
            settings.settingsTab = this == OVERLAYS
                    ? CREATE_OVERLAY
                    : OVERLAYS;
            settings.init();
        }
    }
}
