package org.vmstudio.visor.api.compatibility.multiversion.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if <1.21.9 {
/*import org.lwjgl.glfw.GLFW;
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
*///?}

/**
 * Cross-version facade over [InputConstants]
 */
@Facade
public final class McInputConstants {
    //? if >=1.21.9 {
    public static final int MOD_SHIFT = InputConstants.MOD_SHIFT;
    //?} else {
    /*public static final int MOD_SHIFT = GLFW.GLFW_MOD_SHIFT;
    *///?}

    //? if >=26.3 {
    public static final InputConstants.Type KEYBOARD = InputConstants.Type.KEYBOARD;
    //?} else {
    /*public static final InputConstants.Type KEYBOARD = InputConstants.Type.KEYSYM;
    *///?}

    private McInputConstants() {
    }

    public static boolean isKeyDown(int key) {
        //? if >=26.3 {
        return InputConstants.isKeyDown(key);
        //?} elif >=1.21.9 {
        /*return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key);
        *///?} else {
        /*return InputConstants.isKeyDown(McMinecraftClient.windowHandle(), key);
        *///?}
    }

    public static void grabMouse(double x, double y) {
        //? if >=26.3 {
        InputConstants.grabMouse(Minecraft.getInstance().getWindow(), x, y);
        //?} elif >=1.21.9 {
        /*InputConstants.grabOrReleaseMouse(Minecraft.getInstance().getWindow(), InputConstants.CURSOR_DISABLED, x, y);
        *///?} else {
        /*InputConstants.grabOrReleaseMouse(McMinecraftClient.windowHandle(), InputConstants.CURSOR_DISABLED, x, y);
        *///?}
    }

    public static void releaseMouse(double x, double y) {
        //? if >=26.3 {
        InputConstants.releaseMouse(Minecraft.getInstance().getWindow(), x, y);
        //?} elif >=1.21.9 {
        /*InputConstants.grabOrReleaseMouse(Minecraft.getInstance().getWindow(), InputConstants.CURSOR_NORMAL, x, y);
        *///?} else {
        /*InputConstants.grabOrReleaseMouse(McMinecraftClient.windowHandle(), InputConstants.CURSOR_NORMAL, x, y);
        *///?}
    }
}
