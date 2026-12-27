package org.vmstudio.visor.core.client.gui.screens.settings;

import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiUtils;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
import me.phoenixra.atumvr.api.misc.color.AtumColor;
import org.vmstudio.visor.api.common.addon.VisorAddon;
import org.vmstudio.visor.core.client.ClientContext;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import org.vmstudio.visor.api.compatibility.multiversion.gui.widget.types.McObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McScreen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class VRSettingsAddonsScreen extends McScreen {

    private static final int BUTTON_SPACING = 5;

    private final Screen previousScreen;

    private AddonList list;

    public VRSettingsAddonsScreen(Screen previous) {
        super(Component.translatable("visor.options.main.addons"));
        this.previousScreen = previous;
    }

    @Override
    protected void init() {
        super.init();

        this.list = new AddonList(
                this.width, this.height - 64,
                32, 24
        );

        List<Button> addonButtons = createAddonButtons((this.list.getRowWidth() - BUTTON_SPACING) / 2);
        for (int i = 0; i < addonButtons.size(); i += 2) {
            this.list.addRow(
                    new AddonEntry(
                            addonButtons.get(i),
                            i + 1 < addonButtons.size() ? addonButtons.get(i + 1) : null
                    )
            );
        }
        list.mcSetRenderBackground(false);
        McGuiUtils.setRenderTopAndBottom(list, false);
        this.addWidget(this.list);

        //Back button
        this.addRenderableWidget(
                Button.builder(Component.translatable("gui.back"), btn -> onClose())
                        .bounds(this.width / 2 - 100, this.height - 27, 200, 20)
                        .build()
        );
    }

    private List<Button> createAddonButtons(int buttonWidth) {
        List<Button> buttons = new ArrayList<>();
        for (VisorAddon addon : ClientContext.addonManager.getAddons()) {
            Screen settingsScreen = addon.createAddonSettingsScreen(this);
            if (settingsScreen == null) {
                continue;
            }
            buttons.add(
                    Button.builder(
                                    addon.getAddonName().copy().append("..."),
                                    btn -> McMinecraftClient.setScreen(settingsScreen)
                            )
                            .size(buttonWidth, 20)
                            .build()
            );
        }
        return buttons;
    }

    @Override
    public void onClose() {
        ClientContext.settingsManager.saveOptions();
        McMinecraftClient.setScreen(this.previousScreen);
    }

    @Override
    protected void mcRenderContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        McGuiUtils.render(this.list, guiGraphics, mouseX, mouseY, partialTicks);

        McGuiGraphics.drawCenteredString(guiGraphics, this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);

        super.mcRenderContents(guiGraphics, mouseX, mouseY, partialTicks);
    }


    private static class AddonList extends McObjectSelectionList<AddonEntry> {
        public AddonList(int width, int height, int top, int itemHeight) {
            super(MC, width, height, 0, top, itemHeight);
        }

        private void addRow(AddonEntry entry) {
            addEntry(entry);
        }

        @Override
        protected int mcScrollbarX() {
            return this.width - 6;
        }

        @Override
        public int getRowWidth() {
            return Math.min(300, this.width - 50);
        }

        @Override
        protected void mcRenderContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
            guiGraphics.fill(
                    mcListLeft(), mcListTop(),
                    mcListRight(), mcListBottom(),
                    AtumColor.BLACK.withAlpha(0.5f).asInt()
            );
            mcRenderDefault(guiGraphics, mouseX, mouseY, partialTick);
        }
    }


    private static class AddonEntry extends McObjectSelectionList.Entry<AddonEntry> {
        private final Button leftButton, rightButton;

        public AddonEntry(@NotNull Button leftButton, @Nullable Button rightButton) {
            this.leftButton = leftButton;
            this.rightButton = rightButton;
        }

        @Override
        protected void mcRenderRow(GuiGraphicsExtractor guiGraphics, int top, int left, int rowWidth,
                                   int mouseX, int mouseY, boolean hovering, float partialTicks) {
            int btnW = leftButton.getWidth();
            int totalW = btnW + (rightButton != null ? btnW + BUTTON_SPACING : 0);
            int startX = left + (rowWidth - totalW) / 2;

            leftButton.setX(startX);
            leftButton.setY(top);
            McGuiUtils.render(leftButton, guiGraphics, mouseX, mouseY, partialTicks);

            if (rightButton != null) {
                rightButton.setX(startX + btnW + BUTTON_SPACING);
                rightButton.setY(top);
                McGuiUtils.render(rightButton, guiGraphics, mouseX, mouseY, partialTicks);
            }
        }

        @Override
        public boolean mcMouseClicked(double mouseX, double mouseY, int button, int modifiers, boolean doubleClick) {
            if (McGuiInput.mouseClicked(leftButton, mouseX, mouseY, button, modifiers, doubleClick)) return true;
            return rightButton != null
                    && McGuiInput.mouseClicked(rightButton, mouseX, mouseY, button, modifiers, doubleClick);
        }

        @Override
        public @NotNull Component getNarration() {
            return Component.empty();
        }
    }

}
