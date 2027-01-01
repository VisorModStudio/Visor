package org.vmstudio.visor.api.client.input;


import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.vmstudio.visor.api.ModLoader;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.gui.overlays.framework.VROverlayScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.input.McInputConstants;
import org.vmstudio.visor.api.compatibility.multiversion.input.McKeyboardHandler;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.input.McMouseHandler;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
import org.vmstudio.visor.api.compatibility.multiversion.util.McClientUtils;

import java.util.BitSet;
import java.util.HashMap;
import java.util.Locale;

public class InputHelper {
    public static final int MOD_SHIFT = McInputConstants.MOD_SHIFT;
    public static final int CURSOR_NORMAL = 0x34001;
    public static final int CURSOR_DISABLED = 0x34003;

    // F25 in GLFW, no key at all in SDL
    private static final InputConstants.Key UNUSED_KEY = McInputConstants.KEYBOARD.getOrCreate(314);

    private static final BitSet heldKeys = new BitSet();

    private static @Nullable KeyMapping emulatedKeyMapping;

    private static final HashMap<Character, Integer> keyCodes = new HashMap<>();


    public static void grabOrReleaseMouse(int cursorMode, double x, double y) {
        if (cursorMode == CURSOR_DISABLED) {
            McInputConstants.grabMouse(x, y);
        } else {
            McInputConstants.releaseMouse(x, y);
        }
    }


    /* ------- MOUSE ------- */

    public static void pressMouse(@NotNull MouseButtonType button, int modifiers) {
        McMouseHandler.onButton(
                Minecraft.getInstance().mouseHandler, button.getId(), InputConstants.PRESS, modifiers
        );
    }
    public static void pressMouse(@NotNull MouseButtonType button) {
        pressMouse(button, McGuiInput.currentModifiers());
    }


    public static void releaseMouse(@NotNull MouseButtonType button, int modifiers) {
        McMouseHandler.onButton(
                Minecraft.getInstance().mouseHandler, button.getId(), InputConstants.RELEASE, modifiers
        );
    }
    public static void releaseMouse(@NotNull MouseButtonType button) {
        releaseMouse(button, McGuiInput.currentModifiers());
    }

    public static boolean isMousePressed(@NotNull MouseButtonType button){
        var mouseHandler =  Minecraft.getInstance().mouseHandler;
        switch (button){
            case LEFT ->{
                return mouseHandler.isLeftPressed();
            }
            case RIGHT ->{
                return mouseHandler.isRightPressed();
            }
            case MIDDLE ->{
                return mouseHandler.isMiddlePressed();
            }
        }
        return false;
    }

    public static void setMousePos(double x, double y) {
        McMouseHandler.onMove(Minecraft.getInstance().mouseHandler, x, y);
    }


    public static void scrollMouse(double xOffset, double yOffset) {
        Minecraft.getInstance().mouseHandler.onScroll(McMinecraftClient.windowHandle(), xOffset, yOffset);
    }

    /* ------- KEYBOARD ------- */

    public static void pressKey(int key, int modifiers) {
        if (key < 0) return;
        heldKeys.set(key);
        McKeyboardHandler.keyPress(
                Minecraft.getInstance().keyboardHandler, key, InputConstants.PRESS, modifiers
        );
    }

    public static void pressKey(int key) {
        pressKey(key, McGuiInput.currentModifiers());
    }


    public static void releaseKey(int key, int modifiers) {
        if (key < 0) return;
        heldKeys.clear(key);
        McKeyboardHandler.keyPress(
                Minecraft.getInstance().keyboardHandler, key, InputConstants.RELEASE, modifiers
        );
    }
    public static void releaseKey(int key) {
        releaseKey(key, McGuiInput.currentModifiers());
    }



    public static boolean isKeyDown(int key) {
        if (key < 0) return false;
        return heldKeys.get(key) || McInputConstants.isKeyDown(key);
    }
    public static boolean isKeyDown(InputConstants.Key key) {
        return key.getType() == McInputConstants.KEYBOARD
                && key.getValue() != InputConstants.UNKNOWN.getValue()
                && isKeyDown(key.getValue());
    }

    public static boolean isVirtualKeyDown(int key) {
        return key >= 0 && heldKeys.get(key);
    }


    public static void updateKeyMapping(@NotNull KeyMapping key, boolean pressed){
        key.setDown(pressed);
        if(pressed){
            key.clickCount++;
        }
    }


    public static void pressKeyMapping(@NotNull KeyMapping key){
        pressKey(ModLoader.get().getModifierKey(key));
        emulateKeyMapping(key, InputConstants.PRESS);
    }
    public static void pressKeyMapping(@NotNull String keyId){
        var key = getKeyMapping(keyId);
        if(key != null) pressKeyMapping(key);
    }

    public static void releaseKeyMapping(@NotNull KeyMapping key){
        emulateKeyMapping(key, InputConstants.RELEASE);
        key.setDown(false);
        releaseKey(ModLoader.get().getModifierKey(key));
    }
    public static void releaseKeyMapping(@NotNull String keyId){
        var key = getKeyMapping(keyId);
        if(key != null) releaseKeyMapping(key);
    }

    private static void emulateKeyMapping(@NotNull KeyMapping key, int action){
        var mc = Minecraft.getInstance();
        int modifiers = McGuiInput.currentModifiers();
        var boundKey = InputConstants.getKey(key.saveString());
        boolean isMouse = boundKey.getType() == InputConstants.Type.MOUSE;
        boolean needsKey = key.isUnbound()
                || !isMouse && boundKey.getType() != McInputConstants.KEYBOARD;

        emulatedKeyMapping = key;
        if(needsKey) key.setKey(UNUSED_KEY);
        try {
            if(isMouse){
                McMouseHandler.onButton(mc.mouseHandler, boundKey.getValue(), action, modifiers);
            } else {
                int keyCode = needsKey ? UNUSED_KEY.getValue() : boundKey.getValue();
                McKeyboardHandler.keyPress(mc.keyboardHandler, keyCode, action, modifiers);
            }
        } finally {
            if(needsKey) key.setKey(boundKey);
            emulatedKeyMapping = null;
        }
    }

    public static @Nullable KeyMapping getEmulatedKeyMapping() {
        return emulatedKeyMapping;
    }


    public static @Nullable KeyMapping getKeyMapping(String keyId) {
        return KeyMapping.ALL.get(keyId);
    }


    public static boolean canChangeStateForKey(@NotNull KeyMapping key) {
        var options = Minecraft.getInstance().options;
        //vanilla reads these from raw key events
        return key != options.keyFullscreen
                && key != options.keyScreenshot
                && !McClientUtils.isDebugKeyMapping(key);
    }


    /* ------- KEYBOARD TEXT ------- */

    public static int getKeyCode(char character) {
        return keyCodes.getOrDefault(
                Character.toUpperCase(character),
                -1
        );
    }



    public static int getKeyCode(@Nullable String name) {
        if (name == null || name.isBlank()) return -1;

        String normalized = name.trim()
                .toLowerCase(Locale.ROOT)
                .replace(' ', '_');
        if (normalized.length() == 1) {
            return getKeyCode(normalized.charAt(0));
        }
        try {
            InputConstants.Key key = InputConstants.getKey(
                    "key.keyboard." + normalized
            );
            return key.getType() == McInputConstants.KEYBOARD
                    ? key.getValue()
                    : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    public static void pressChar(char character) {
        pressKey(getKeyCode(character));
    }
    public static void pressChar(char character, int modifiers) {
        pressKey(getKeyCode(character), modifiers);
    }
    public static void releaseChar(char character) {
        releaseKey(getKeyCode(character));
    }
    public static void releaseChar(char character, int modifiers) {
        releaseKey(getKeyCode(character), modifiers);
    }


    public static boolean sendChar(char character, int modifiers) {
        var keyboardAccessor = VisorAPI.client().getGuiManager()
                .getOverlayManager()
                .getKeyboardAccessor();
        Screen screen = keyboardAccessor.getAttachedTo();
        if(screen instanceof VROverlayScreen overlay){
            //overlays
            overlay.mcCharTyped(character,modifiers);
            return true;
        }
        Minecraft mc = Minecraft.getInstance();
        if(McMinecraftClient.screen() != null) {
            McKeyboardHandler.charTyped(mc.keyboardHandler, character, modifiers);
            return true;
        }
        return false;
    }

    public static void typeChar(char character, int modifiers) {
        if(sendChar(character, modifiers)) return;

        //keybindings
        int keyCode = getKeyCode(character);
        if(keyCode == -1) return;
        pressKey(keyCode);
        releaseKey(keyCode);

    }
    public static void typeChar(char character) {
        typeChar(character, 0);
    }
    public static void typeChars(CharSequence characters) {
        characters.chars().forEach(c -> typeChar((char) c));
    }



    static {
        // GLFW gives digits and letters their ASCII values, SDL scancodes are ordered as on the keyboard
        int[] digits = {
                InputConstants.KEY_0, InputConstants.KEY_1, InputConstants.KEY_2, InputConstants.KEY_3,
                InputConstants.KEY_4, InputConstants.KEY_5, InputConstants.KEY_6, InputConstants.KEY_7,
                InputConstants.KEY_8, InputConstants.KEY_9
        };
        for (char c = '0'; c <= '9'; c++) {
            keyCodes.put(c, digits[c - '0']);
        }
        int[] letters = {
                InputConstants.KEY_A, InputConstants.KEY_B, InputConstants.KEY_C, InputConstants.KEY_D,
                InputConstants.KEY_E, InputConstants.KEY_F, InputConstants.KEY_G, InputConstants.KEY_H,
                InputConstants.KEY_I, InputConstants.KEY_J, InputConstants.KEY_K, InputConstants.KEY_L,
                InputConstants.KEY_M, InputConstants.KEY_N, InputConstants.KEY_O, InputConstants.KEY_P,
                InputConstants.KEY_Q, InputConstants.KEY_R, InputConstants.KEY_S, InputConstants.KEY_T,
                InputConstants.KEY_U, InputConstants.KEY_V, InputConstants.KEY_W, InputConstants.KEY_X,
                InputConstants.KEY_Y, InputConstants.KEY_Z
        };
        for (char c = 'A'; c <= 'Z'; c++) {
            keyCodes.put(c, letters[c - 'A']);
        }
        keyCodes.put('`', InputConstants.KEY_GRAVE);
        keyCodes.put('-', InputConstants.KEY_MINUS);
        keyCodes.put('=', InputConstants.KEY_EQUALS);
        keyCodes.put('[', InputConstants.KEY_LBRACKET);
        keyCodes.put(']', InputConstants.KEY_RBRACKET);
        keyCodes.put('\\', InputConstants.KEY_BACKSLASH);
        keyCodes.put(';', InputConstants.KEY_SEMICOLON);
        keyCodes.put('\'', InputConstants.KEY_APOSTROPHE);
        keyCodes.put(',', InputConstants.KEY_COMMA);
        keyCodes.put('.', InputConstants.KEY_PERIOD);
        keyCodes.put('/', InputConstants.KEY_SLASH);
    }

}
