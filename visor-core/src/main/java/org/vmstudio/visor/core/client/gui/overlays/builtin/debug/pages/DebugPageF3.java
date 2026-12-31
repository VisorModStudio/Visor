package org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages;

import com.google.common.collect.Lists;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McDebugScreen;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.DebugColumn;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.DebugPage;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.DebugPageRows;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.DebugProfiler;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.VROverlayDebugPanel;
import org.vmstudio.visor.extensions.client.GuiExtension;

import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class DebugPageF3 extends DebugPage {
    private static final int BUTTON_WIDTH = 119;

    private List<Component> leftLines = List.of();
    private List<Component> rightLines = List.of();

    private DebugProfiler profiler;

    public DebugPageF3() {
        super("f3", 9, VROverlayDebugPanel.FOOTER_HEIGHT);
    }

    /**
     * Takes the lines F3 is about to draw, if it draws on this page
     */
    public static boolean takeLines(@NotNull List<String> lines, boolean left) {
        return takeComponents(Lists.transform(lines, Component::nullToEmpty), left);
    }

    public static boolean takeComponents(@NotNull List<Component> lines, boolean left) {
        if (VROverlayScreen.getRenderingOverlay() instanceof VROverlayDebugPanel panel
                && panel.getPage() instanceof DebugPageF3 page) {
            if (left) {
                page.leftLines = List.copyOf(lines);
            } else {
                page.rightLines = List.copyOf(lines);
            }
            return true;
        }
        return false;
    }

    @Override
    protected void init(@NotNull VROverlayDebugPanel panel) {
        profiler = new DebugProfiler(
                panel.width / 2, panel.width / 2,
                panel.height - VROverlayDebugPanel.HEADER_HEIGHT - VROverlayDebugPanel.FOOTER_HEIGHT
        );
        panel.addList(profiler);

        addShortcut(panel, "hitboxes", it -> McDebugScreen.toggleHitboxes());
        addShortcut(panel, "chunk_borders", it -> McDebugScreen.toggleChunkBorders());
        addShortcut(panel, "reload_chunks", it -> McDebugScreen.reloadChunks());
        addShortcut(panel, "clear_chat", it -> McMinecraftClient.chat().clearMessages(false));
        panel.addFooterButton(
                Component.translatable("visor.debug.profiler"),
                BUTTON_WIDTH,
                it -> McDebugScreen.toggleProfiler()
        );
    }

    private static void addShortcut(VROverlayDebugPanel panel, String id, Button.OnPress onPress) {
        panel.addFooterButton(
                Component.translatable("visor.screen.pause_menu.button." + id),
                BUTTON_WIDTH,
                onPress
        );
    }

    @Override
    protected void refresh(@NotNull DebugColumn left, @NotNull DebugColumn right) {
        leftLines.forEach(line -> left.addText(line, false));

        profiler.refresh();
        if (profiler.getEntries().isEmpty()) {
            rightLines.forEach(line -> right.addText(line, true));
        } else {
            left.addText(Component.empty(), false);
            rightLines.forEach(line -> left.addText(line, false));
        }
    }

    @Override
    protected void render(@NotNull VROverlayDebugPanel panel,
                          @NotNull GuiGraphicsExtractor guiGraphics) {
        leftLines = List.of();
        rightLines = List.of();
        if (!McDebugScreen.canRender()) {
            McGuiGraphics.drawString(
                    guiGraphics, MC.font, "Join a world to see F3",
                    VROverlayDebugPanel.MARGIN, VROverlayDebugPanel.HEADER_HEIGHT + VROverlayDebugPanel.MARGIN,
                    DebugPageRows.LABEL_COLOR,
                    false
            );
            return;
        }
        guiGraphics.enableScissor(
                0, VROverlayDebugPanel.HEADER_HEIGHT,
                panel.width, panel.height - VROverlayDebugPanel.FOOTER_HEIGHT
        );
        // Make F3 see window size as size of debug panel
        int panelHeight = panel.height;
        panel.height = panelHeight - VROverlayDebugPanel.HEADER_HEIGHT - VROverlayDebugPanel.FOOTER_HEIGHT;
        McGuiGraphics.pushPose(guiGraphics);
        McGuiGraphics.translate(guiGraphics, 0, VROverlayDebugPanel.HEADER_HEIGHT);
        try {
            ((GuiExtension) McMinecraftClient.hud()).visor$renderDebugScreen(guiGraphics);
        } finally {
            McGuiGraphics.popPose(guiGraphics);
            panel.height = panelHeight;
            guiGraphics.disableScissor();
        }
    }
}
