package org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import org.vmstudio.visor.core.client.debug.DebugReport;
import org.vmstudio.visor.core.client.debug.info.DebugInfoSystem;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.DebugPageRows;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.VROverlayDebugPanel;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class DebugPageSystem extends DebugPageRows {
    private static final int BUTTON_WIDTH = 120;

    private Component saveResult = Component.empty();

    public DebugPageSystem() {
        super("system", new DebugInfoSystem(), VROverlayDebugPanel.FOOTER_HEIGHT);
    }

    @Override
    protected void init(@NotNull VROverlayDebugPanel panel) {
        saveResult = Component.empty();
        panel.addFooterButton(Component.translatable("visor.debug.report.save"), BUTTON_WIDTH,
                it -> saveResult = DebugReport.save(null));
    }

    @Override
    protected void render(@NotNull VROverlayDebugPanel panel,
                          @NotNull GuiGraphicsExtractor guiGraphics) {
        McGuiGraphics.drawString(
                guiGraphics, MC.font, saveResult,
                2 * VROverlayDebugPanel.MARGIN + BUTTON_WIDTH, panel.height - VROverlayDebugPanel.FOOTER_HEIGHT + 9,
                0xFFFFFFFF, false
        );
    }
}
