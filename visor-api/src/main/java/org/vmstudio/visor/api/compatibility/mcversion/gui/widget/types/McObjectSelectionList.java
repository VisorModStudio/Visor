package org.vmstudio.visor.api.compatibility.mcversion.gui.widget.types;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import org.vmstudio.visor.api.compatibility.mcversion.framework.Adapter;

/**
 * Cross-version adapter for [ObjectSelectionList]
 */
@Adapter
@Environment(EnvType.CLIENT)
public abstract class McObjectSelectionList<E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {

    protected McObjectSelectionList(Minecraft minecraft,
                                    int width, int height,
                                    int x, int y,
                                    int itemHeight) {
        //? if >=1.20.3 {
        super(minecraft, width, height, y, itemHeight);
        this.setX(x);
        //?} else {
        /*super(minecraft, width, height, y, y + height, itemHeight);
        this.setLeftPos(x);
        *///?}
    }


    // ------- CROSS-VERSION HOOKS -------

    protected void mcRenderContents(GuiGraphicsExtractor guiGraphics,
                                    int mouseX, int mouseY,
                                    float partialTick) {
        mcRenderDefault(guiGraphics, mouseX, mouseY, partialTick);
    }



    protected final void mcRenderDefault(GuiGraphicsExtractor guiGraphics,
                                         int mouseX, int mouseY,
                                         float partialTick) {
        //? if >=26.1 {
        super.extractWidgetRenderState(guiGraphics, mouseX, mouseY, partialTick);
        //?} elif >=1.20.3 {
        /*super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        *///?} else {
        /*super.render(guiGraphics, mouseX, mouseY, partialTick);
        *///?}
    }


    protected int mcScrollbarX() {
        //? if >=1.21.4 {
        return super.scrollBarX();
        //?} else {
        /*return super.getScrollbarPosition();
        *///?}
    }


    public void mcSetRenderBackground(boolean render) {
        //? if <1.20.5 {
        /*super.setRenderBackground(render);
        *///?}
    }


    protected final int mcListLeft() {
        //? if >=1.20.3 {
        return getX();
        //?} else {
        /*return x0;
        *///?}
    }
    protected final int mcListRight() {
        //? if >=1.20.3 {
        return getRight();
        //?} else {
        /*return x1;
        *///?}
    }

    protected final int mcListTop() {
        //? if >=1.20.3 {
        return getY();
        //?} else {
        /*return y0;
        *///?}
    }
    protected final int mcListBottom() {
        //? if >=1.20.3 {
        return getBottom();
        //?} else {
        /*return y1;
        *///?}
    }


    // ------- MC-VERSION SPECIFIC IMPLEMENTATION -------

    //? if >=26.1 {
    @Override
    public final void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?} elif >=1.20.3 {
    /*@Override
    public final void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    public final void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderContents(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?}

    //? if >=1.21.4 {
    @Override
    protected final int scrollBarX() {
        return mcScrollbarX();
    }
    //?} else {
    /*@Override
    protected final int getScrollbarPosition() {
        return mcScrollbarX();
    }
    *///?}

}
