package org.vmstudio.visor.api.compatibility.multiversion.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
//? if >=1.21.9 {
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
//?}
import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over the F3 screen and its shortcuts
 */
@Facade
@Environment(EnvType.CLIENT)
public final class McDebugScreen {
    private McDebugScreen() {
    }

    public static boolean isOpen() {
        if (McMinecraftClient.isHudHidden()) {
            return false;
        }
        //? if >=1.21.11 {
        return Minecraft.getInstance().debugEntries.isOverlayVisible();
        //?} elif >=1.21.9 {
        /*return Minecraft.getInstance().debugEntries.isF3Visible();
        *///?} elif >=1.20.2 {
        /*return Minecraft.getInstance().getDebugOverlay().showDebugScreen();
        *///?} else {
        /*return Minecraft.getInstance().options.renderDebug;
        *///?}
    }

    public static void toggle() {
        //? if >=1.21.11 {
        Minecraft.getInstance().debugEntries.toggleDebugOverlay();
        //?} elif >=1.21.9 {
        /*Minecraft.getInstance().debugEntries.toggleF3Visible();
        *///?} elif >=1.20.2 {
        /*Minecraft.getInstance().getDebugOverlay().toggleOverlay();
        *///?} else {
        /*Minecraft.getInstance().options.renderDebug = !Minecraft.getInstance().options.renderDebug;
        *///?}
    }

    public static boolean canRender() {
        //? if >=1.21.9 {
        return true;
        //?} else {
        /*return Minecraft.getInstance().level != null && Minecraft.getInstance().player != null;
        *///?}
    }

    // ------- SHORTCUTS -------

    public static void toggleHitboxes() {
        //? if >=1.21.9 {
        Minecraft.getInstance().debugEntries.toggleStatus(DebugScreenEntries.ENTITY_HITBOXES);
        //?} else {
        /*var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderHitBoxes(!dispatcher.shouldRenderHitBoxes());
        *///?}
    }

    public static void toggleChunkBorders() {
        //? if >=1.21.9 {
        Minecraft.getInstance().debugEntries.toggleStatus(DebugScreenEntries.CHUNK_BORDERS);
        //?} else {
        /*Minecraft.getInstance().debugRenderer.switchRenderChunkborder();
        *///?}
    }

    public static void toggleProfiler() {
        //? if >=1.20.2 {
        Minecraft.getInstance().getDebugOverlay().toggleProfilerChart();
        //?} else {
        /*Minecraft.getInstance().options.renderDebugCharts = !Minecraft.getInstance().options.renderDebugCharts;
        *///?}
    }

    public static void reloadChunks() {
        //? if >=26.2 {
        Minecraft.getInstance().levelExtractor.allChanged();
        //?} else {
        /*Minecraft.getInstance().levelRenderer.allChanged();
        *///?}
    }
}
