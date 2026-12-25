package org.vmstudio.visor.api.compatibility.multiversion.gui;

import com.google.common.collect.MapMaker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.util.Util;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Bridge;
import java.util.Map;
//? if >=1.21.9 {
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
//?}
//? if >=26.3 {
import org.lwjgl.sdl.SDLKeyboard;
//?} elif >=1.21.9 {
/*import net.minecraft.client.input.InputQuirks;
*///?} else {
/*import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
*///?}

/**
 * Cross-version bridge over input for GUI
 */
@Bridge
@Environment(EnvType.CLIENT)
public final class McGuiInput {
    private McGuiInput() {
    }


    // ------- DOUBLE CLICKS -------
    private static final long DOUBLE_CLICK_MS = 250L;
    private static final Map<Object, LastClick> LAST_CLICKS = new MapMaker().weakKeys().makeMap();

    private record LastClick(long time, int button) {
    }

    @FunctionalInterface
    public interface ClickHandler {
        boolean click(boolean doubleClick);
    }

    public static boolean trackDoubleClick(Object target, int button, ClickHandler handler) {
        long now = Util.getMillis();
        LastClick last = LAST_CLICKS.get(target);
        boolean doubleClick = last != null && last.button() == button && now - last.time() < DOUBLE_CLICK_MS;
        if (!handler.click(doubleClick)) {
            return false;
        }
        LAST_CLICKS.put(target, new LastClick(now, button));
        return true;
    }


    // ------- INPUT -------

    public static boolean mouseClicked(GuiEventListener listener,
                                       double mouseX, double mouseY, int button,
                                       int modifiers, boolean doubleClick) {
        //? if >=1.21.9 {
        return listener.mouseClicked(mouseButtonEvent(mouseX, mouseY, button, modifiers), doubleClick);
        //?} else {
        /*return listener.mouseClicked(mouseX, mouseY, button);
        *///?}
    }

    public static boolean mouseReleased(GuiEventListener listener,
                                        double mouseX, double mouseY, int button, int modifiers) {
        //? if >=1.21.9 {
        return listener.mouseReleased(mouseButtonEvent(mouseX, mouseY, button, modifiers));
        //?} else {
        /*return listener.mouseReleased(mouseX, mouseY, button);
        *///?}
    }

    public static boolean mouseDragged(GuiEventListener listener,
                                       double mouseX, double mouseY, int button, int modifiers,
                                       double dragX, double dragY) {
        //? if >=1.21.9 {
        return listener.mouseDragged(mouseButtonEvent(mouseX, mouseY, button, modifiers), dragX, dragY);
        //?} else {
        /*return listener.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        *///?}
    }

    public static boolean mouseScrolled(GuiEventListener listener,
                                        double mouseX, double mouseY, double verticalAmount) {
        //? if >=1.20.2 {
        return listener.mouseScrolled(mouseX, mouseY, 0, verticalAmount);
        //?} else {
        /*return listener.mouseScrolled(mouseX, mouseY, verticalAmount);
        *///?}
    }

    public static boolean keyPressed(GuiEventListener listener,
                                     int keyCode, int scanCode, int modifiers) {
        //? if >=1.21.9 {
        return listener.keyPressed(new KeyEvent(keyCode, scanCode, modifiers));
        //?} else {
        /*return listener.keyPressed(keyCode, scanCode, modifiers);
        *///?}
    }

    public static boolean keyReleased(GuiEventListener listener,
                                      int keyCode, int scanCode, int modifiers) {
        //? if >=1.21.9 {
        return listener.keyReleased(new KeyEvent(keyCode, scanCode, modifiers));
        //?} else {
        /*return listener.keyReleased(keyCode, scanCode, modifiers);
        *///?}
    }

    public static boolean charTyped(GuiEventListener listener, char chr, int modifiers) {
        //? if >=1.21.9 {
        return listener.charTyped(characterEvent(chr, modifiers));
        //?} else {
        /*return listener.charTyped(chr, modifiers);
        *///?}
    }


    // ------- KEY MODIFIERS -------

    public static boolean hasControlDown() {
        //? if >=1.21.9 {
        return Minecraft.getInstance().hasControlDown();
        //?} else {
        /*return Screen.hasControlDown();
        *///?}
    }

    public static boolean hasShiftDown() {
        //? if >=1.21.9 {
        return Minecraft.getInstance().hasShiftDown();
        //?} else {
        /*return Screen.hasShiftDown();
        *///?}
    }

    public static boolean hasAltDown() {
        //? if >=1.21.9 {
        return Minecraft.getInstance().hasAltDown();
        //?} else {
        /*return Screen.hasAltDown();
        *///?}
    }

    public static boolean isCopy(int keyCode) {
        //? if >=1.21.9 {
        return keyEvent(keyCode, currentModifiers()).isCopy();
        //?} else {
        /*return Screen.isCopy(keyCode);
        *///?}
    }

    public static boolean isCut(int keyCode) {
        //? if >=1.21.9 {
        return keyEvent(keyCode, currentModifiers()).isCut();
        //?} else {
        /*return Screen.isCut(keyCode);
        *///?}
    }

    public static boolean isPaste(int keyCode) {
        //? if >=1.21.9 {
        return keyEvent(keyCode, currentModifiers()).isPaste();
        //?} else {
        /*return Screen.isPaste(keyCode);
        *///?}
    }

    public static boolean isSelectAll(int keyCode) {
        //? if >=1.21.9 {
        return keyEvent(keyCode, currentModifiers()).isSelectAll();
        //?} else {
        /*return Screen.isSelectAll(keyCode);
        *///?}
    }

    public static int currentModifiers() {
        //? if >=26.3 {
        // SDL key modifiers; hasControlDown is the physical Ctrl key
        return (hasShiftDown() ? InputConstants.MOD_SHIFT : 0)
                | (hasControlDown() ? InputConstants.MOD_CONTROL : 0)
                | (hasAltDown() ? InputConstants.MOD_ALT : 0);
        //?} elif >=1.21.9 {
        /*// hasControlDown is the edit-shortcut key there, Cmd on macOS
        return (hasShiftDown() ? InputConstants.MOD_SHIFT : 0)
                | (hasControlDown() ? InputQuirks.EDIT_SHORTCUT_KEY_MODIFIER : 0)
                | (hasAltDown() ? InputConstants.MOD_ALT : 0);
        *///?} else {
        /*return (hasShiftDown() ? GLFW.GLFW_MOD_SHIFT : 0)
                | (hasControlDown() ? GLFW.GLFW_MOD_CONTROL : 0)
                | (hasAltDown() ? GLFW.GLFW_MOD_ALT : 0);
        *///?}
    }

    //? if >=1.21.9 {
    public static MouseButtonEvent mouseButtonEvent(double mouseX, double mouseY, int button, int modifiers) {
        return new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(button, modifiers));
    }

    public static CharacterEvent characterEvent(char chr, int modifiers) {
        //? if >=26.1 {
        return new CharacterEvent(chr);
        //?} else {
        /*return new CharacterEvent(chr, modifiers);
        *///?}
    }

    public static int modifiers(CharacterEvent event) {
        //? if >=26.1 {
        return currentModifiers();
        //?} else {
        /*return event.modifiers();
        *///?}
    }

    public static KeyEvent keyEvent(int keyCode, int modifiers) {
        //? if >=26.3 {
        // vanilla matches edit shortcuts by this layout key code, not by the scancode
        return new KeyEvent(keyCode, SDLKeyboard.SDL_GetKeyFromScancode(keyCode, (short) modifiers, true), modifiers);
        //?} else {
        /*return new KeyEvent(keyCode, 0, modifiers);
        *///?}
    }
    //?}
}
