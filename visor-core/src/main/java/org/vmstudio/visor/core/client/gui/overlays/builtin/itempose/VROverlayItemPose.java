package org.vmstudio.visor.core.client.gui.overlays.builtin.itempose;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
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

import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class VROverlayItemPose extends VROverlayRoomPanel {
    public static final String ID = "item_pose";

    private static final GuiTexture BACKGROUND = OptionTextures.BACKGROUND_256x128;
    private static final int GUI_SCALE = 3;
    private static final int MARGIN = 14;
    private static final int FOOTER_Y = 95;

    private final ItemRepositioner repositioner = new ItemRepositioner();

    private List<HeldItemWidgetSet> heldItems = List.of();
    private ButtonImaged resetAllButton;
    private boolean resetAllAsked;

    public VROverlayItemPose(@NotNull VisorAddon owner, @NotNull String id) {
        super(owner, id, 0.43f);
    }

    @Override
    protected void init() {
        clearWidgets();
        addRenderableWidget(new ButtonImaged(
                new WidgetInfoButtonImaged()
                        .pos(width - MARGIN - 10, 12)
                        .size(10, 10)
                        .setTexture(SettingsTextures.BUTTON_CLOSE)
                        .setTextureHovered(SettingsTextures.BUTTON_CLOSE_HOVERED),
                it -> setEnabled(false)
        ));

        heldItems = List.of(
                new HeldItemWidgetSet(HandType.MAIN, repositioner, MARGIN, 47),
                new HeldItemWidgetSet(HandType.OFFHAND, repositioner, MARGIN, 71)
        );
        heldItems.forEach(it -> it.initWidgets().forEach(this::addRenderableWidget));

        resetAllButton = addRenderableWidget(HeldItemWidgetSet.createButton(
                width - MARGIN - 132, FOOTER_Y + 4, 76,
                Component.empty(),
                it -> resetAll()
        ));
        addRenderableWidget(HeldItemWidgetSet.createButton(
                width - MARGIN - 52, FOOTER_Y + 4, 48,
                Component.translatable("gui.done"),
                it -> setEnabled(false)
        ));
    }

    @Override
    protected void onPreRender(GuiGraphicsExtractor guiGraphics,
                               int mouseX, int mouseY,
                               float partialTicks) {
        if (MC.player == null) {
            return;
        }
        BACKGROUND.blit(guiGraphics, 0, 0, width, height);
        drawText(guiGraphics, getName(), MARGIN, 12, 180, 10, false);
        drawText(guiGraphics, Component.translatable("visor.overlay.item_pose.hint.hold"), MARGIN, 26, HeldItemWidgetSet.WIDTH, 8, true);

        heldItems.forEach(it -> it.onPreRender(guiGraphics, mouseX, mouseY, partialTicks));

        OptionTextures.GRAY_TEXTURE.blit(guiGraphics, MARGIN, FOOTER_Y, HeldItemWidgetSet.WIDTH, HeldItemWidgetSet.HEIGHT);
        drawText(guiGraphics, Component.translatable("visor.overlay.item_pose.count", getItemPoseSettings().modifiedItemsCount()), MARGIN + 4, FOOTER_Y + 7, 88, 8, false);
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
        resetAllAsked &= resetAllButton.isHovered();
        resetAllButton.visible = getItemPoseSettings().modifiedItemsCount() > 0;
        resetAllButton.setMessage(Component.translatable(
                resetAllAsked ? "visor.button.confirm" : "visor.overlay.item_pose.reset_all"
        ));
    }

    private void resetAll() {
        if (!resetAllAsked) {
            resetAllAsked = true;
            return;
        }
        resetAllAsked = false;
        getItemPoseSettings().clear();
        getItemPoseSettings().save();
    }


    // POSE AND VISIBILITY
    @Override
    protected void onEnable() {
        VisorAPI.eventBus().registerListener(getOwner(), repositioner);
    }

    @Override
    protected void onDisable() {
        repositioner.stop();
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


    private static void drawText(GuiGraphicsExtractor guiGraphics, Component text,
                                 int x, int y, int width, int height, boolean center) {
        GuiHelper.renderScalableText(
                guiGraphics, MC.font,
                text.getString(),
                VROverlaySettings.TEXT_COLOR.asInt(),
                x, y, width, height,
                center
        );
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
