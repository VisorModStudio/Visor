package org.vmstudio.visor.api.compatibility.multiversion.render.texture;

import com.mojang.blaze3d.platform.NativeImage;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [NativeImage]
 */
@Facade
public final class McNativeImage {
    private McNativeImage() {
    }

    public static void setPixelArgb(NativeImage self, int x, int y, int argb) {
        //? if >=1.21.2 {
        self.setPixel(x, y, argb);
        //?} else {
        /*int abgr = (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
        self.setPixelRGBA(x, y, abgr);
        *///?}
    }

    public static int getPixelArgb(NativeImage self, int x, int y) {
        //? if >=1.21.2 {
        return self.getPixel(x, y);
        //?} else {
        /*int abgr = self.getPixelRGBA(x, y);
        return (abgr & 0xFF00FF00) | ((abgr >> 16) & 0xFF) | ((abgr & 0xFF) << 16);
        *///?}
    }
}
