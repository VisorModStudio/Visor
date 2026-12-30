package org.vmstudio.visor.core.client.gui.overlays.builtin.debug;

import lombok.Getter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public abstract class DebugPage {
    @Getter
    private final Component title;
    @Getter
    private final int lineHeight;
    @Getter
    private final int bottomSpace;

    protected DebugPage(@NotNull String id, int lineHeight, int bottomSpace) {
        title = Component.translatable("visor.debug.page." + id);
        this.lineHeight = lineHeight;
        this.bottomSpace = bottomSpace;
    }

    protected void init(@NotNull VROverlayDebugPanel panel) {
    }

    protected abstract void refresh(@NotNull DebugColumn left, @NotNull DebugColumn right);

    protected void render(@NotNull VROverlayDebugPanel panel,
                          @NotNull GuiGraphicsExtractor guiGraphics) {
    }
}
