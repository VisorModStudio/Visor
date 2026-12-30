package org.vmstudio.visor.core.client.gui.overlays.builtin.debug.pages;

import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.debug.info.DebugInfoTracking;
import org.vmstudio.visor.core.client.render.decoration.effects.debug.DebugMarker;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.DebugPageRows;
import org.vmstudio.visor.core.client.gui.overlays.builtin.debug.VROverlayDebugPanel;

import java.util.Comparator;

public class DebugPageTracking extends DebugPageRows {
    private static final int BUTTON_WIDTH = 120;

    public DebugPageTracking() {
        super("tracking", new DebugInfoTracking(), VROverlayDebugPanel.FOOTER_HEIGHT);
    }

    @Override
    protected void init(@NotNull VROverlayDebugPanel panel) {
        ClientContext.decorationRenderer.getEffectsRegistry().getAllComponents().stream()
                .filter(DebugMarker.class::isInstance)
                .map(DebugMarker.class::cast)
                .sorted(Comparator.comparing(DebugMarker::getId))
                .forEach(
                        marker -> panel.addFooterButton(
                                switchText(marker), BUTTON_WIDTH,
                                it -> {
                                    marker.setEnabled(!marker.isEnabled());
                                    it.setMessage(switchText(marker));
                                }
                        )
                );
    }

    private static Component switchText(DebugMarker marker) {
        return CommonComponents.optionStatus(marker.getName(), marker.isEnabled());
    }
}
