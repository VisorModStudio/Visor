package org.vmstudio.visor.api.compatibility.multiversion.render.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [DynamicTexture]
 */
@Facade
public final class McDynamicTexture {
    private McDynamicTexture() {
    }

    public static DynamicTexture create(String name, NativeImage image) {
        //? if >=1.21.5 {
        return new DynamicTexture(() -> name, image);
        //?} else {
        /*return new DynamicTexture(image);
        *///?}
    }
}
