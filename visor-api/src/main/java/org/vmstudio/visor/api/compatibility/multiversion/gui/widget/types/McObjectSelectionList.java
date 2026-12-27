package org.vmstudio.visor.api.compatibility.multiversion.gui.widget.types;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Adapter;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
import org.vmstudio.visor.api.compatibility.multiversion.gui.widget.McGuiEventListener;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}

/**
 * Cross-version adapter for [ObjectSelectionList]
 */
@Adapter
@Environment(EnvType.CLIENT)
public abstract class McObjectSelectionList<E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {


    @Environment(EnvType.CLIENT)
    public abstract static class Entry<E extends Entry<E>> extends ObjectSelectionList.Entry<E>
            implements McGuiEventListener {

        // ------- CROSS-VERSION HOOKS -------

        protected abstract void mcRenderRow(GuiGraphicsExtractor guiGraphics,
                                            int top, int left, int rowWidth,
                                            int mouseX, int mouseY, boolean hovering, float partialTick);

        @Override
        public boolean mcMouseClicked(double mouseX, double mouseY, int button, int modifiers, boolean doubleClick) {
            //? if >=1.21.9 {
            return super.mouseClicked(McGuiInput.mouseButtonEvent(mouseX, mouseY, button, modifiers), doubleClick);
            //?} else {
            /*return super.mouseClicked(mouseX, mouseY, button);
            *///?}
        }


        // ------- MC-VERSION SPECIFIC IMPLEMENTATION -------

        //? if >=26.1 {
        @Override
        public final void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY,
                                         boolean hovering, float partialTick) {
            mcRenderRow(guiGraphics, getY(), getX(), getWidth(), mouseX, mouseY, hovering, partialTick);
        }
        //?} elif >=1.21.9 {
        /*@Override
        public final void renderContent(GuiGraphics guiGraphics, int mouseX, int mouseY,
                                        boolean hovering, float partialTick) {
            mcRenderRow(guiGraphics, getY(), getX(), getWidth(), mouseX, mouseY, hovering, partialTick);
        }
        *///?} else {
        /*@Override
        public final void render(GuiGraphics guiGraphics, int index,
                                 int top, int left, int rowWidth, int rowHeight,
                                 int mouseX, int mouseY, boolean hovering, float partialTick) {
            mcRenderRow(guiGraphics, top, left, rowWidth, mouseX, mouseY, hovering, partialTick);
        }
        *///?}

        //? if >=1.21.9 {
        @Override
        public final boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            return mcMouseClicked(event.x(), event.y(), event.button(), event.modifiers(), doubleClick);
        }
        //?} else {
        /*@Override
        public final boolean mouseClicked(double mouseX, double mouseY, int button) {
            return McGuiInput.trackDoubleClick(this, button, doubleClick ->
                    mcMouseClicked(mouseX, mouseY, button, McGuiInput.currentModifiers(), doubleClick));
        }
        *///?}
    }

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
