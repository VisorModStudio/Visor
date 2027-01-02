package org.vmstudio.visor.core.client.gui.overlays.builtin.itempose;

import lombok.Getter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.lists.WidgetSetList;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.overlays.builtin.settings.VROverlaySettings;
import org.vmstudio.visor.core.client.settings.itemposes.ItemIdentity;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseOffset;
import org.vmstudio.visor.core.client.settings.itemposes.ItemPoseSettings;

import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class ModifiedItemEntry extends WidgetSetList.Entry {
    private static final int BUTTON_WIDTH = 56;

    private final ItemIdentity identity;
    private final ItemStack itemStack;
    @Getter
    private final String name;
    private final String variant;

    private ButtonImaged resetButton;
    private ItemPoseOffset offsetBeforeReset;

    public ModifiedItemEntry(@NotNull ItemIdentity identity) {
        super(identity.toString(), () -> {});
        this.identity = identity;
        itemStack = identity.createItemStack();
        name = itemStack.isEmpty() ? identity.item().toString() : itemStack.getHoverName().getString();
        variant = identity.hasVariants() ? HeldItemWidgetSet.getIdentityText(identity).getString() : "";
    }

    public boolean matchesSearch(@NotNull String search) {
        return GuiHelper.matchesSearch(name + " " + identity.item() + " " + identity.example(), search);
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> initWidgets() {
        resetButton = HeldItemWidgetSet.createButton(
                0, 0, BUTTON_WIDTH, 16,
                Component.empty(),
                it -> resetOrUndo()
        );
        onTick();
        return getWidgets();
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> getWidgets() {
        return List.of((T) resetButton);
    }

    @Override
    public void onTick() {
        resetButton.setMessage(Component.translatable(
                isModified() ? "visor.overlay.item_pose.reset" : "visor.overlay.item_pose.undo"
        ));
    }

    @Override
    public void onPreRender(@NotNull GuiGraphicsExtractor guiGraphics,
                            int mouseX, int mouseY,
                            float partialTicks) {
        OptionTextures.GRAY_TEXTURE.blit(guiGraphics, getX(), getY(), getWidth(), getHeight());
        McGuiGraphics.renderItem(guiGraphics, itemStack, getX() + 4, getY() + 3);

        int textWidth = getWidth() - BUTTON_WIDTH - 34;
        GuiHelper.renderScalableText(
                guiGraphics, MC.font, name,
                (isModified() ? VROverlaySettings.TEXT_COLOR : HeldItemWidgetSet.INACTIVE_TEXT_COLOR).asInt(),
                getX() + 26, getY() + (variant.isEmpty() ? 7 : 3), textWidth, 9,
                false
        );
        GuiHelper.renderScalableText(
                guiGraphics, MC.font, variant,
                (isModified() ? VROverlaySettings.ID_TEXT_COLOR : HeldItemWidgetSet.INACTIVE_TEXT_COLOR).asInt(),
                getX() + 26, getY() + 13, textWidth, 7,
                false
        );

        resetButton.setX(getX() + getWidth() - BUTTON_WIDTH - 4);
        resetButton.setY(getY() + 3);
    }

    private void resetOrUndo() {
        if (isModified()) {
            offsetBeforeReset = getItemPoseSettings().get(identity);
            getItemPoseSettings().set(identity, ItemPoseOffset.NONE);
        } else {
            getItemPoseSettings().set(identity, offsetBeforeReset);
        }
        getItemPoseSettings().save();
    }

    private boolean isModified() {
        return getItemPoseSettings().get(identity) != ItemPoseOffset.NONE;
    }

    private static ItemPoseSettings getItemPoseSettings() {
        return ClientContext.settingsManager.getItemPoseSettings();
    }
}
