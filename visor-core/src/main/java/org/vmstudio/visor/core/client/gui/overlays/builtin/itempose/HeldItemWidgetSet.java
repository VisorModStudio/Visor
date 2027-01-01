package org.vmstudio.visor.core.client.gui.overlays.builtin.itempose;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.sets.WidgetSet;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.overlays.builtin.settings.VROverlaySettings;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseOffset;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseSettings;

import java.util.List;
import java.util.function.Consumer;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class HeldItemWidgetSet implements WidgetSet {
    static final int WIDTH = 228;
    static final int HEIGHT = 21;
    private static final int SCALE_STEP_PERCENT = 5;

    private final HandType hand;
    private final ItemRepositioner repositioner;
    private final int x, y;

    private ButtonImaged smallerButton;
    private ButtonImaged biggerButton;
    private ButtonImaged resetButton;

    public HeldItemWidgetSet(@NotNull HandType hand,
                             @NotNull ItemRepositioner repositioner,
                             int x, int y) {
        this.hand = hand;
        this.repositioner = repositioner;
        this.x = x;
        this.y = y;
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> initWidgets() {
        smallerButton = createButton(
                x + 112, y + 4, 13,
                Component.literal("-"),
                it -> changeScale(-SCALE_STEP_PERCENT)
        );
        biggerButton = createButton(
                x + 155, y + 4, 13,
                Component.literal("+"),
                it -> changeScale(SCALE_STEP_PERCENT)
        );
        resetButton = createButton(
                x + 172, y + 4, 52,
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
        return List.of((T) smallerButton, (T) biggerButton, (T) resetButton);
    }

    @Override
    public void onTick() {
        boolean movable = MC.player != null && repositioner.canMoveItem(hand);
        smallerButton.visible = movable;
        biggerButton.visible = movable;
        resetButton.visible = movable && getItemPoseOffset() != ItemPoseOffset.NONE;
    }

    @Override
    public void onPreRender(@NotNull GuiGraphicsExtractor guiGraphics,
                            int mouseX, int mouseY,
                            float partialTicks) {
        OptionTextures.GRAY_TEXTURE.blit(guiGraphics, x, y, WIDTH, HEIGHT);

        boolean rightHand = hand.asHumanoidArm(ClientContext.localPlayer.isLeftHanded()) == HumanoidArm.RIGHT;
        String handName = getText(rightHand ? "hand.right" : "hand.left");
        if (getHeldItem().isEmpty()) {
            drawNames(guiGraphics, handName, getText("state.empty"));
            return;
        }

        boolean movable = repositioner.canMoveItem(hand);
        String state = !movable ? "state.fixed" : getItemPoseOffset() == ItemPoseOffset.NONE ? "state.unmodified" : "state.modified";
        drawNames(guiGraphics, getHeldItem().getHoverName().getString(), handName + ", " + getText(state));
        if (movable) {
            GuiHelper.renderScalableText(
                    guiGraphics, MC.font,
                    getScalePercent() + "%",
                    VROverlaySettings.TEXT_COLOR.asInt(),
                    x + 126, y + 4, 28, 13,
                    true
            );
        }
    }

    private void drawNames(GuiGraphicsExtractor guiGraphics, String name, String details) {
        GuiHelper.renderScalableText(
                guiGraphics, MC.font,
                name, VROverlaySettings.TEXT_COLOR.asInt(),
                x + 4, y + 3, 104, 9,
                false
        );
        GuiHelper.renderScalableText(
                guiGraphics, MC.font,
                details, VROverlaySettings.ID_TEXT_COLOR.asInt(),
                x + 4, y + 12, 104, 7,
                false
        );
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
        ItemPoseSettings itemPoseSettings = ClientContext.settingsManager.getItemPoseSettings();
        itemPoseSettings.set(getHeldItem().getItem(), offset);
        itemPoseSettings.save();
    }

    private ItemPoseOffset getItemPoseOffset() {
        return ClientContext.settingsManager.getItemPoseSettings().get(getHeldItem().getItem());
    }

    private ItemStack getHeldItem() {
        return MC.player.getItemInHand(hand.asInteractionHand());
    }

    static ButtonImaged createButton(int x, int y, int width, Component text, Consumer<ButtonImaged> onPress) {
        return new ButtonImaged(
                new WidgetInfoButtonImaged()
                        .pos(x, y)
                        .size(width, 13)
                        .setTexture(OptionTextures.BLACK_TEXTURE)
                        .highlight(OptionTextures.HOVERED_HIGHLIGHT, OptionTextures.SELECTED_HIGHLIGHT)
                        .setTextColor(VROverlaySettings.TEXT_COLOR)
                        .setDynamicTextScale(true)
                        .setText(text),
                onPress
        );
    }

    private static String getText(String key) {
        return Component.translatable("visor.overlay.item_pose." + key).getString();
    }
}
