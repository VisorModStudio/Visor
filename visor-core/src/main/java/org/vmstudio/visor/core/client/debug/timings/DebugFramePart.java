package org.vmstudio.visor.core.client.debug.timings;

import lombok.Getter;
import org.vmstudio.visor.api.client.render.VRRenderPass;

public enum DebugFramePart {
    TICKS("Input and game ticks"),
    GUI("HUD and overlays"),
    LEFT_EYE("Left eye"),
    RIGHT_EYE("Right eye"),
    MIRROR("Mirror and cameras"),
    HANDOVER("Send to the headset"),
    REST("Rest");

    @Getter
    private final String label;

    DebugFramePart(String label) {
        this.label = label;
    }

    public static DebugFramePart of(VRRenderPass renderPass) {
        return switch (renderPass) {
            case EYE_LEFT -> LEFT_EYE;
            case EYE_RIGHT -> RIGHT_EYE;
            default -> MIRROR;
        };
    }
}
