package org.vmstudio.visor.api.compatibility.multiversion.render.texture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.vmstudio.visor.api.compatibility.multiversion.McIdentifier;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Facade;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Cross-version facade over [TextureManager]
 */
@Facade
public final class McTextureManager {
    private static final AtomicInteger DYNAMIC_TEXTURE_ID = new AtomicInteger();

    private McTextureManager() {
    }

    public static Identifier register(String namespace, String name, DynamicTexture texture) {
        Identifier id = McIdentifier.create(namespace,
                "dynamic/" + name + "_" + DYNAMIC_TEXTURE_ID.incrementAndGet());
        Minecraft.getInstance().getTextureManager().register(id, texture);
        return id;
    }
}
