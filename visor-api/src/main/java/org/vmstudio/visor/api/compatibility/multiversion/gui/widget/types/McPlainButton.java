package org.vmstudio.visor.api.compatibility.multiversion.gui.widget.types;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Adapter;

/**
 * Cross-version adapter for a [Button; Button.Plain]
 */
//? if >=1.21.11 {
@Adapter
@Environment(EnvType.CLIENT)
public class McPlainButton extends Button.Plain {
//?} else {
/*@Environment(EnvType.CLIENT)
@Adapter
public class McPlainButton extends Button {
*///?}

    protected McPlainButton(int x, int y, int width, int height, Component message,
                            OnPress onPress, CreateNarration createNarration) {
        super(x, y, width, height, message, onPress, createNarration);
    }


    // ------- CROSS-VERSION HOOKS -------

    protected void mcRenderContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        //? if >=26.1 {
        super.extractContents(guiGraphics, mouseX, mouseY, partialTick);
        //?} elif >=1.21.11 {
        /*super.renderContents(guiGraphics, mouseX, mouseY, partialTick);
        *///?} else {
        /*super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        *///?}
    }


    // ------- MC-VERSION SPECIFIC IMPLEMENTATION -------


    //? if >=26.1 {
    @Override
    protected final void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?} elif >=1.21.11 {
    /*@Override
    protected final void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?}
}
