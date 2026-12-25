package org.vmstudio.visor.api.compatibility.multiversion.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Adapter;

/**
 * Cross-version adapter for [Renderable]
 */
@Adapter
@Environment(EnvType.CLIENT)
public interface McRenderable extends Renderable {

    // ------- CROSS-VERSION HOOKS -------

    void mcRender(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick);


    // ------- MC-VERSION SPECIFIC IMPLEMENTATION -------

    //? if >=26.1 {
    @Override
    default void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRender(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?} else {
    /*@Override
    default void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRender(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?}
}
