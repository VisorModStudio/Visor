package org.vmstudio.visor.api.compatibility.multiversion.render.texture;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

/**
 * Cross-version facade over [TextureAtlasSprite]
 */
@Facade
public final class McTextureAtlasSprite {
    private McTextureAtlasSprite() {
    }

    public static float uvShrinkRatio(TextureAtlasSprite self) {
        //? if >=1.21.11 {
        return 0.0F;
        //?} else {
        /*return self.uvShrinkRatio();
        *///?}
    }
}
