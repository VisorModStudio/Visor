package org.vmstudio.visor.api.compatibility.multiversion;

import net.minecraft.client.Minecraft;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [DeltaTracker]
 */
@Facade
public final class McDeltaTracker {
    private McDeltaTracker() {
    }

    public static float deltaFrameTicks() {
        //? if >=1.21.2 {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks();
        //?} elif >=1.21 {
        /*return Minecraft.getInstance().getTimer().getGameTimeDeltaTicks();
        *///?} else {
        /*return Minecraft.getInstance().getDeltaFrameTime();
        *///?}
    }

    public static float partialTick() {
        //? if >=1.21.2 {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
        //?} elif >=1.21 {
        /*return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        *///?} else {
        /*return Minecraft.getInstance().getFrameTime();
        *///?}
    }
}
