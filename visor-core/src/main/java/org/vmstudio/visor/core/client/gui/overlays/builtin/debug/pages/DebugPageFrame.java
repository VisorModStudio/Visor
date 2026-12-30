package org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.debug.info.DebugInfoFrame;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.DebugColumn;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.DebugPageRows;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.VROverlayDebugPanel;
import org.vmstudio.visor.core.client.provider.openxr.XrProvider;
import org.vmstudio.visor.core.client.debug.timings.DebugFrameTimings;

import java.util.List;

public class DebugPageFrame extends DebugPageRows {
    private static final int BAR_WIDTH = 2;
    private static final int BAR_COLOR = 0xFF4C9FD8;
    private static final int SLOW_BAR_COLOR = 0xFFFF6A5A;
    private static final int LIMIT_COLOR = 0xFFFFFFFF;

    private static final int GRAPH_HEIGHT = 90;
    private static final float LIMIT_HEIGHT = 0.4f;


    private List<DebugFrameTimings.Frame> frames = List.of();
    private float refreshRate;

    public DebugPageFrame() {
        super("frame", new DebugInfoFrame(), GRAPH_HEIGHT + 20);
    }

    @Override
    protected void refresh(@NotNull DebugColumn left, @NotNull DebugColumn right) {
        super.refresh(left, right);
        frames = List.copyOf(ClientContext.renderer.getFrameTimings().getFrames());
        refreshRate = ((XrProvider) ClientContext.visor.getVrProvider()).queryRefreshRate();
    }

    @Override
    protected void render(@NotNull VROverlayDebugPanel panel,
                          @NotNull GuiGraphicsExtractor guiGraphics) {
        int left = VROverlayDebugPanel.MARGIN;
        int right = panel.width - VROverlayDebugPanel.MARGIN;
        int bottom = panel.height - VROverlayDebugPanel.MARGIN;

        int bars = Math.min(frames.size(), (right - left) / BAR_WIDTH);
        int posX = right - bars * BAR_WIDTH;
        for (DebugFrameTimings.Frame frame : frames.subList(frames.size() - bars, frames.size())) {
            float height = LIMIT_HEIGHT * GRAPH_HEIGHT * frame.workNanos() * refreshRate / 1.0e9f;
            guiGraphics.fill(
                    posX, bottom - Math.min(GRAPH_HEIGHT, Math.round(height)),
                    posX + BAR_WIDTH - 1, bottom,
                    frame.headsetFrames(refreshRate) > 2 ? SLOW_BAR_COLOR : BAR_COLOR
            );
            posX += BAR_WIDTH;
        }
        int limitY = bottom - Math.round(LIMIT_HEIGHT * GRAPH_HEIGHT);
        guiGraphics.fill(left, limitY, right, limitY + 1, LIMIT_COLOR);
    }
}
