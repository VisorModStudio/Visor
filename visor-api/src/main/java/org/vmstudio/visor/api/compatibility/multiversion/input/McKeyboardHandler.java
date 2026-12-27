package org.vmstudio.visor.api.compatibility.multiversion.input;

import net.minecraft.client.KeyboardHandler;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;

/**
 * Cross-version facade over [KeyboardHandler]
 */
@Facade
public final class McKeyboardHandler {
    private McKeyboardHandler() {
    }

    public static void keyPress(KeyboardHandler self, int key, int action, int modifiers) {
        //? if >=1.21.9 {
        self.keyPress(McMinecraftClient.windowHandle(), action, McGuiInput.keyEvent(key, modifiers));
        //?} else {
        /*self.keyPress(McMinecraftClient.windowHandle(), key, 0, action, modifiers);
        *///?}
    }

    public static void charTyped(KeyboardHandler self, char character, int modifiers) {
        //? if >=1.21.9 {
        self.charTyped(McMinecraftClient.windowHandle(), McGuiInput.characterEvent(character, modifiers));
        //?} else {
        /*self.charTyped(McMinecraftClient.windowHandle(), character, modifiers);
        *///?}
    }
}
