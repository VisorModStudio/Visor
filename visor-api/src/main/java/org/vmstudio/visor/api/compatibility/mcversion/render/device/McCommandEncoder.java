package org.vmstudio.visor.api.compatibility.mcversion.render.device;

import com.mojang.blaze3d.systems.RenderSystem;
import org.vmstudio.visor.api.compatibility.mcversion.framework.Facade;

/**
 * Cross-version facade over [CommandEncoder]
 */
@Facade
public final class McCommandEncoder {
    private McCommandEncoder() {
    }

    public static void submit() {
        //? if >=26.2 {
        RenderSystem.getDevice().createCommandEncoder().submit();
        //?}
    }
}
