package org.vmstudio.visor.api.compatibility.multiversion.input;

import net.minecraft.client.MouseHandler;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonInfo;
//?}

/**
 * Cross-version facade over [MouseHandler]
 */
@Facade
public final class McMouseHandler {
    private McMouseHandler() {
    }

    public static void onButton(MouseHandler self, int button, int action, int modifiers) {
        //? if >=1.21.9 {
        self.onButton(McMinecraftClient.windowHandle(), new MouseButtonInfo(button, modifiers), action);
        //?} else {
        /*self.onPress(McMinecraftClient.windowHandle(), button, action, modifiers);
        *///?}
    }

    public static void onMove(MouseHandler self, double x, double y) {
        //? if >=26.3 {
        self.onMove(McMinecraftClient.windowHandle(), x, y, x - self.xpos(), y - self.ypos());
        //?} else {
        /*self.onMove(McMinecraftClient.windowHandle(), x, y);
        *///?}
    }
}
