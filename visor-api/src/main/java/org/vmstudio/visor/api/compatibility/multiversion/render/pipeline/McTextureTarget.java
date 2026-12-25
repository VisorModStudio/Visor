package org.vmstudio.visor.api.compatibility.multiversion.render.pipeline;

import com.mojang.blaze3d.pipeline.TextureTarget;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;
//? if >=26.2 {
import com.mojang.renderpearl.api.GpuFormat;
//?}

/**
 * Cross-version facade over [TextureTarget]
 */
@Facade
public final class McTextureTarget {
    private McTextureTarget() {
    }

    public static TextureTarget create(String label, int width, int height, boolean useDepth) {
        //? if >=26.3 {
        return new TextureTarget(label, width, height, GpuFormat.RGBA8_UNORM, useDepth ? GpuFormat.D32_FLOAT : null);
        //?} elif >=26.2 {
        /*return new TextureTarget(label, width, height, useDepth, GpuFormat.RGBA8_UNORM);
        *///?} elif >=1.21.5 {
        /*return new TextureTarget(label, width, height, useDepth);
        *///?} elif >=1.21.2 {
        /*return new TextureTarget(width, height, useDepth);
        *///?} else {
        /*return new TextureTarget(width, height, useDepth, net.minecraft.client.Minecraft.ON_OSX);
        *///?}
    }
}
