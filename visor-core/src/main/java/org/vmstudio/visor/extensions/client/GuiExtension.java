package org.vmstudio.visor.extensions.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface GuiExtension {

    boolean visor$getShowPlayerList();

    void visor$renderDebugScreen(GuiGraphicsExtractor guiGraphics);


}
