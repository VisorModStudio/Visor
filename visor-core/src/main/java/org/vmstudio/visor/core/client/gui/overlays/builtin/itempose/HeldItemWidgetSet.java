package org.vmstudio.visor.core.client.gui.overlays.builtin.itempose;

import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.sets.WidgetSet;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.overlays.builtin.settings.VROverlaySettings;
import org.vmstudio.visor.core.client.settings.itemposes.ItemIdentity;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseOffset;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseSettings;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class HeldItemWidgetSet implements WidgetSet {
    static final int WIDTH = 112;
    private static final int HEIGHT = 98;
    private static final float ICON_SCALE = 1.75f;
    private static final int SCALE_STEP_PERCENT = 5;
    private static final int TOOLTIP_GAP = 6;

    static final AtumColor INACTIVE_TEXT_COLOR = VROverlaySettings.TEXT_COLOR.blend(AtumColor.BLACK, 0.55f);

    private final HumanoidArm arm;
    private final ItemRepositioner repositioner;
    private final Map<HandType, HeldItemIdentity> heldIdentities;
    private final int x, y;

    private ButtonImaged identityButton;
    private ButtonImaged smallerButton;
    private ButtonImaged biggerButton;
    private ButtonImaged resetButton;

    public HeldItemWidgetSet(@NotNull HumanoidArm arm,
                             @NotNull ItemRepositioner repositioner,
                             @NotNull Map<HandType, HeldItemIdentity> heldIdentities,
                             int x, int y) {
        this.arm = arm;
        this.repositioner = repositioner;
        this.heldIdentities = heldIdentities;
        this.x = x;
        this.y = y;
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> initWidgets() {
        identityButton = createButton(
                x + 36, y + 28, 72, 16,
                Component.empty(),
                it -> getHeldIdentity().chooseNext()
        );
        identityButton.setTooltip(Tooltip.create(
                Component.translatable("visor.overlay.item_pose.identity.tooltip")
        ));
        smallerButton = createButton(
                x + 4, y + 49, 30, 20,
                Component.literal("-"),
                it -> changeScale(-SCALE_STEP_PERCENT)
        );
        biggerButton = createButton(
                x + 78, y + 49, 30, 20,
                Component.literal("+"),
                it -> changeScale(SCALE_STEP_PERCENT)
        );
        resetButton = createButton(
                x + 4, y + 74, 104, 20,
                Component.translatable("visor.overlay.item_pose.reset"),
                it -> setOffset(ItemPoseOffset.NONE)
        );
        onTick();
        return getWidgets();
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> getWidgets() {
        return List.of((T) identityButton, (T) smallerButton, (T) biggerButton, (T) resetButton);
    }

    @Override
    public void onTick() {
        if (MC.player != null) {
            getHeldIdentity().onTick();
            identityButton.setMessage(getIdentityText(getHeldIdentity().getChosen()));
        }
        boolean movable = MC.player != null && repositioner.canMoveItem(getHand());
        identityButton.visible = movable && getHeldIdentity().hasChoice();
        smallerButton.visible = movable;
        biggerButton.visible = movable;
        resetButton.visible = movable;
        setActive(resetButton, movable && isChosenModified());
    }

    @Override
    public void onPreRender(@NotNull GuiGraphicsExtractor guiGraphics,
                            int mouseX, int mouseY,
                            float partialTicks) {
        OptionTextures.GRAY_TEXTURE.blit(guiGraphics, x, y, WIDTH, HEIGHT);

        String handName = getText(arm == HumanoidArm.RIGHT ? "hand.right" : "hand.left");
        GuiHelper.renderScalableText(
                guiGraphics, MC.font,
                handName + ", " + getText(getStateKey()),
                VROverlaySettings.ID_TEXT_COLOR.asInt(),
                x + 4, y + 5, 104, 7,
                false
        );

        ItemStack heldItem = getHeldItem();
        if (heldItem.isEmpty()) {
            return;
        }
        McGuiGraphics.pushPose(guiGraphics);
        McGuiGraphics.translate(guiGraphics, x + 4, y + 16);
        McGuiGraphics.scale(guiGraphics, ICON_SCALE, ICON_SCALE);
        McGuiGraphics.renderItem(guiGraphics, heldItem, 0, 0);
        McGuiGraphics.popPose(guiGraphics);

        GuiHelper.renderScalableText(
                guiGraphics, MC.font,
                heldItem.getHoverName().getString(),
                VROverlaySettings.TEXT_COLOR.asInt(),
                x + 36, y + (identityButton.visible ? 16 : 26), 72, 9,
                false
        );
        if (repositioner.canMoveItem(getHand())) {
            GuiHelper.renderScalableText(
                    guiGraphics, MC.font,
                    getScalePercent() + "%",
                    VROverlaySettings.TEXT_COLOR.asInt(),
                    x + 36, y + 49, 40, 20,
                    true
            );
        }
    }

    private String getStateKey() {
        if (getHeldItem().isEmpty()) {
            return "state.empty";
        }
        if (!repositioner.canMoveItem(getHand())) {
            return "state.fixed";
        }
        ItemIdentity saved = getItemPoseSettings().findSaved(getHeldItem());
        if (saved == null) {
            return "state.unmodified";
        }
        return getHeldIdentity().hasChoice() && saved.isShared() ? "state.shared" : "state.modified";
    }

    private void changeScale(int percent) {
        float scale = (getScalePercent() + percent) / 100.0f;
        setOffset(getItemPoseOffset().withScale(
                Mth.clamp(scale, ItemPoseOffset.MIN_SCALE, ItemPoseOffset.MAX_SCALE)
        ));
    }

    private int getScalePercent() {
        return Math.round(getItemPoseOffset().scale() * 100);
    }

    private void setOffset(ItemPoseOffset offset) {
        getItemPoseSettings().set(getHeldIdentity().getChosen(), offset);
        getItemPoseSettings().save();
    }

    private ItemPoseOffset getItemPoseOffset() {
        return getItemPoseSettings().get(getHeldItem());
    }

    private boolean isChosenModified() {
        return getItemPoseSettings().get(getHeldIdentity().getChosen()) != ItemPoseOffset.NONE;
    }

    private HandType getHand() {
        return HandType.fromMcArm(arm, ClientContext.localPlayer.isLeftHanded());
    }

    private HeldItemIdentity getHeldIdentity() {
        return heldIdentities.get(getHand());
    }

    private ItemStack getHeldItem() {
        return MC.player.getItemInHand(getHand().asInteractionHand());
    }

    static ButtonImaged createButton(int x, int y, int width, int height,
                                     Component text, Consumer<ButtonImaged> onPress) {
        return new ButtonImaged(
                new WidgetInfoButtonImaged()
                        .pos(x, y)
                        .size(width, height)
                        .setTexture(OptionTextures.BLACK_TEXTURE)
                        .highlight(OptionTextures.HOVERED_HIGHLIGHT, OptionTextures.SELECTED_HIGHLIGHT)
                        .setTextColor(VROverlaySettings.TEXT_COLOR)
                        .setDynamicTextScale(true)
                        .setText(text),
                onPress
        ) {
            @Override
            protected @NotNull ClientTooltipPositioner mcTooltipPositioner() {
                return (screenWidth, screenHeight, mouseX, mouseY, tooltipWidth, tooltipHeight) -> {
                    int below = getY() + getHeight() + TOOLTIP_GAP;
                    int above = getY() - TOOLTIP_GAP - tooltipHeight;
                    return new Vector2i(
                            Mth.clamp(getX(), TOOLTIP_GAP, screenWidth - TOOLTIP_GAP - tooltipWidth),
                            below + tooltipHeight + TOOLTIP_GAP <= screenHeight ? below : Math.max(above, TOOLTIP_GAP)
                    );
                };
            }
        };
    }

    static void setActive(ButtonImaged button, boolean active) {
        button.active = active;
        button.getWidgetInfo().setTextColor(active ? VROverlaySettings.TEXT_COLOR : INACTIVE_TEXT_COLOR);
    }

    static Component getIdentityText(ItemIdentity identity) {
        if (identity.isShared()) {
            return Component.translatable("visor.overlay.item_pose.identity.all");
        }
        String name = identity.getShortName();
        return name.isEmpty()
                ? Component.translatable("visor.overlay.item_pose.identity.only_model")
                : Component.translatable("visor.overlay.item_pose.identity.only", name);
    }

    private static String getText(String key) {
        return Component.translatable("visor.overlay.item_pose." + key).getString();
    }

    private static ItemPoseSettings getItemPoseSettings() {
        return ClientContext.settingsManager.getItemPoseSettings();
    }
}
