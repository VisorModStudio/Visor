package org.vmstudio.visor.api.compatibility.multiversion.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=26.1 {
import net.minecraft.util.LightCoordsUtil;
//?} else {
/*import net.minecraft.client.renderer.LightTexture;
*///?}
//? if <26.2 {
/*import net.minecraft.client.renderer.LevelRenderer;
*///?}

/**
 * Cross-version facade over [LightCoordsUtil / LightTexture]
 */
@Facade
public final class McLightCoordsUtil {
    private McLightCoordsUtil() {
    }

    public static int fullBrightLight() {
        //? if >=26.1 {
        return LightCoordsUtil.FULL_BRIGHT;
        //?} else {
        /*return LightTexture.FULL_BRIGHT;
        *///?}
    }

    public static int packedLight(LevelReader level, BlockPos pos) {
        //? if >=26.2 {
        return LightCoordsUtil.getLightCoords(level, pos);
        //?} elif >=26.1 {
        /*return LevelRenderer.getLightCoords(level, pos);
        *///?} else {
        /*return LevelRenderer.getLightColor(level, pos);
        *///?}
    }
}
