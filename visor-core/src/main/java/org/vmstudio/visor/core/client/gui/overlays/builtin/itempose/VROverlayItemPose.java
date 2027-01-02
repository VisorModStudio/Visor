package org.vmstudio.visor.core.client.gui.overlays.builtin.itempose;

import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.gui.GuiTexture;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McScreen;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.api.client.gui.overlays.framework.screen.VROverlayRoomPanel;
import org.vmstudio.visor.core.client.gui.overlays.builtin.settings.SettingsTextures;
import org.vmstudio.visor.core.client.gui.overlays.builtin.settings.VROverlaySettings;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseSettings;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class VROverlayItemPose extends VROverlayRoomPanel {
    public static final String ID = "item_pose";

    static final int MARGIN = 14;
    static final int CONTENT_Y = 39;

    private static final GuiTexture BACKGROUND = OptionTextures.BACKGROUND_256x175;
    private static final int GUI_SCALE = 3;
    private static final int FOOTER_HEIGHT = 20;

    private final Map<HandType, HeldItemIdentity> heldIdentities = new EnumMap<>(Map.of(
            HandType.MAIN, new HeldItemIdentity(HandType.MAIN),
            HandType.OFFHAND, new HeldItemIdentity(HandType.OFFHAND)
    ));
    private final ItemRepositioner repositioner = new ItemRepositioner(heldIdentities);

    private List<HeldItemWidgetSet> heldItems = List.of();
    private ButtonImaged modifiedItemsButton;
    private @Nullable ModifiedItemsWidgetSet modifiedItems;

    public VROverlayItemPose(@NotNull VisorAddon owner, @NotNull String id) {
        super(owner, id, 0.43f);
    }

    @Override
    protected void init() {
        clearWidgets();
        addRenderableWidget(new ButtonImaged(
                new WidgetInfoButtonImaged()
                        .pos(width - MARGIN - 18, MARGIN)
                        .size(18, 18)
                        .setTexture(SettingsTextures.BUTTON_CLOSE)
                        .setTextureHovered(SettingsTextures.BUTTON_CLOSE_HOVERED),
                it -> setEnabled(false)
        ));
        if (modifiedItems != null) {
            modifiedItems.initWidgets().forEach(this::addRenderableWidget);
            addFooterButton(
                    MARGIN, width - 2 * MARGIN,
                    Component.translatable("gui.back"),
                    it -> openPage(null)
            );
            return;
        }

        heldItems = List.of(
                new HeldItemWidgetSet(
                        HumanoidArm.LEFT, repositioner, heldIdentities,
                        MARGIN, CONTENT_Y
                ),
                new HeldItemWidgetSet(
                        HumanoidArm.RIGHT, repositioner, heldIdentities,
                        width - MARGIN - HeldItemWidgetSet.WIDTH, CONTENT_Y
                )
        );
        heldItems.forEach(it -> it.initWidgets().forEach(this::addRenderableWidget));

        ButtonImaged triggerButton = addFooterButton(
                MARGIN, HeldItemWidgetSet.WIDTH,
                Component.translatable("visor.overlay.item_pose.trigger"),
                it -> repositioner.setTriggerMovesItems(!repositioner.isTriggerMovesItems())
        );
        triggerButton.getWidgetInfo()
                .setTextPosOffset(new Vector2i(20, 2))
                .setTextSizeOffset(new Vector2i(-24, -4));
        triggerButton.setTooltip(Tooltip.create(
                Component.translatable("visor.overlay.item_pose.trigger.tooltip")
        ));
        modifiedItemsButton = addFooterButton(
                width - MARGIN - HeldItemWidgetSet.WIDTH, HeldItemWidgetSet.WIDTH,
                Component.empty(),
                it -> openPage(new ModifiedItemsWidgetSet())
        );
    }

    private ButtonImaged addFooterButton(int x, int buttonWidth, Component text, Consumer<ButtonImaged> onPress) {
        ButtonImaged button = addRenderableWidget(HeldItemWidgetSet.createButton(
                x, height - MARGIN - FOOTER_HEIGHT, buttonWidth, FOOTER_HEIGHT,
                text, onPress
        ));
        button.getWidgetInfo().setTexture(OptionTextures.GRAY_TEXTURE);
        return button;
    }

    private void openPage(@Nullable ModifiedItemsWidgetSet modifiedItems) {
        this.modifiedItems = modifiedItems;
        initAgain = true;
    }

    @Override
    protected void onPreRender(GuiGraphicsExtractor guiGraphics,
                               int mouseX, int mouseY,
                               float partialTicks) {
        if (MC.player == null) {
            return;
        }
        BACKGROUND.blit(guiGraphics, 0, 0, width, height);
        if (modifiedItems != null) {
            drawText(
                    guiGraphics, getModifiedItemsText(), VROverlaySettings.TEXT_COLOR,
                    MARGIN, MARGIN + 5, 102, 9
            );
            return;
        }
        drawText(
                guiGraphics, getName(), VROverlaySettings.TEXT_COLOR,
                MARGIN, MARGIN + 2, 206, 9
        );
        if (repositioner.isTriggerMovesItems()) {
            drawText(
                    guiGraphics, Component.translatable("visor.overlay.item_pose.hint.hold"), VROverlaySettings.ID_TEXT_COLOR,
                    MARGIN, MARGIN + 13, 206, 8
            );
        }
        heldItems.forEach(it -> it.onPreRender(guiGraphics, mouseX, mouseY, partialTicks));
    }

    @Override
    protected void onRender(GuiGraphicsExtractor guiGraphics,
                            int mouseX, int mouseY,
                            float partialTicks) {
        if (MC.player == null || modifiedItems != null) {
            return;
        }
        GuiTexture checkbox = repositioner.isTriggerMovesItems()
                ? SettingsTextures.CHECKBOX_BUTTON_SELECTED
                : SettingsTextures.CHECKBOX_BUTTON;
        checkbox.blit(guiGraphics, MARGIN + 4, height - MARGIN - FOOTER_HEIGHT + 4, 12, 12);
    }

    @Override
    protected void onPreTick() {
        if (MC.player == null) {
            setEnabled(false);
        }
    }

    @Override
    protected void onTick() {
        heldItems.forEach(HeldItemWidgetSet::onTick);
        if (modifiedItems != null) {
            modifiedItems.onTick();
            return;
        }
        HeldItemWidgetSet.setActive(modifiedItemsButton, getItemPoseSettings().modifiedItemsCount() > 0);
        modifiedItemsButton.setMessage(getModifiedItemsText());
    }


    // POSE AND VISIBILITY
    @Override
    protected void onEnable() {
        VisorAPI.eventBus().registerListener(getOwner(), repositioner);
    }

    @Override
    protected void onDisable() {
        repositioner.stop();
        repositioner.setTriggerMovesItems(true);
        modifiedItems = null;
        VisorAPI.eventBus().unregisterListener(repositioner);
    }

    @Override
    protected void orient() {
        positionAt(0.9f);
    }

    @Override
    protected boolean updateVisibility() {
        return MC.player != null && McMinecraftClient.screen() == null;
    }


    private static void drawText(GuiGraphicsExtractor guiGraphics, Component text, AtumColor color,
                                 int x, int y, int width, int height) {
        GuiHelper.renderScalableText(
                guiGraphics, MC.font,
                text.getString(),
                color.asInt(),
                x, y, width, height,
                false
        );
    }

    private static Component getModifiedItemsText() {
        return Component.translatable("visor.overlay.item_pose.modified_items", getItemPoseSettings().modifiedItemsCount());
    }

    private static ItemPoseSettings getItemPoseSettings() {
        return ClientContext.settingsManager.getItemPoseSettings();
    }


    // FIXED GUI SCALE AND RESOLUTION
    @Override
    public void updateSize() {
        guiScaleFactor = GUI_SCALE;
        McScreen.initScreen(this, getRequestedWidthScaled(), getRequestedHeightScaled());
    }

    @Override
    public int getRequestedWidth() {
        return BACKGROUND.getWidth() * GUI_SCALE;
    }

    @Override
    public int getRequestedHeight() {
        return BACKGROUND.getHeight() * GUI_SCALE;
    }

    @Override
    public @NotNull Component getName() {
        return Component.translatable("visor.overlay.%s.name".formatted(getId()));
    }

    @Override
    public @NotNull Component getDescription() {
        return Component.translatable("visor.overlay.%s.description".formatted(getId()));
    }
}
