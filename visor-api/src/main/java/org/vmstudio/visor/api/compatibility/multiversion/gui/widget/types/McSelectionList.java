package org.vmstudio.visor.api.compatibility.multiversion.gui.widget.types;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import org.vmstudio.visor.api.compatibility.multiversion.framework.Adapter;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiInput;
import org.vmstudio.visor.api.compatibility.multiversion.gui.widget.McGuiEventListener;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}

/**
 * Cross-version adapter for [AbstractSelectionList]
 */
@Adapter
@Environment(EnvType.CLIENT)
public abstract class McSelectionList<E extends McSelectionList.Entry<E>> extends AbstractSelectionList<E> {


    @Environment(EnvType.CLIENT)
    public abstract static class Entry<E extends Entry<E>> extends AbstractSelectionList.Entry<E>
            implements McGuiEventListener {

        //? if >=1.21.9 {
        int rowIndex;
        //?}


        // ------- CROSS-VERSION HOOKS -------

        protected void mcRenderRowBack(GuiGraphicsExtractor guiGraphics, int index,
                                       int top, int left, int rowWidth, int rowHeight,
                                       int mouseX, int mouseY, boolean hovering, float partialTick) {
        }

        protected abstract void mcRenderRow(GuiGraphicsExtractor guiGraphics, int index,
                                            int top, int left, int rowWidth, int rowHeight,
                                            int mouseX, int mouseY, boolean hovering, float partialTick);


        // ------- MC-VERSION SPECIFIC IMPLEMENTATION -------

        //? if >=1.21.9 {
        @Override
        //? if >=26.1 {
        public final void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY,
                                         boolean hovering, float partialTick) {
        //?} else {
        /*public final void renderContent(GuiGraphics guiGraphics, int mouseX, int mouseY,
                                        boolean hovering, float partialTick) {
        *///?}
            mcRenderRowBack(guiGraphics, rowIndex, getY(), getX(), getWidth(), getHeight(),
                    mouseX, mouseY, hovering, partialTick);
            mcRenderRow(guiGraphics, rowIndex, getY(), getX(), getWidth(), getHeight(),
                    mouseX, mouseY, hovering, partialTick);
        }
        //?} else {
        /*@Override
        public final void renderBack(GuiGraphics guiGraphics, int index,
                                     int top, int left, int rowWidth, int rowHeight,
                                     int mouseX, int mouseY, boolean hovering, float partialTick) {
            mcRenderRowBack(guiGraphics, index, top, left, rowWidth, rowHeight,
                    mouseX, mouseY, hovering, partialTick);
        }

        @Override
        public final void render(GuiGraphics guiGraphics, int index,
                                 int top, int left, int rowWidth, int rowHeight,
                                 int mouseX, int mouseY, boolean hovering, float partialTick) {
            mcRenderRow(guiGraphics, index, top, left, rowWidth, rowHeight,
                    mouseX, mouseY, hovering, partialTick);
        }
        *///?}
    }

    protected McSelectionList(Minecraft minecraft,
                              int width, int height,
                              int x, int y,
                              int itemHeight) {
        //? if >=1.20.3 {
        super(Minecraft.getInstance(),
                width,
                height,
                y,
                itemHeight
        );
        this.setX(x);
        //?} else {
        /*super(Minecraft.getInstance(),
                width,
                height,
                y,
                y + height,
                itemHeight
        );
        this.setLeftPos(x);
        *///?}
    }


    // ------- CROSS-VERSION HOOKS -------

    protected abstract void mcRenderContents(GuiGraphicsExtractor guiGraphics,
                                             int mouseX, int mouseY,
                                             float partialTick);

    protected void mcRenderRows(GuiGraphicsExtractor guiGraphics,
                                int mouseX, int mouseY,
                                float partialTick) {
        //? if >=26.1 {
        super.extractListItems(guiGraphics, mouseX, mouseY, partialTick);
        //?} elif >=1.20.5 {
        /*super.renderListItems(guiGraphics, mouseX, mouseY, partialTick);
        *///?} else {
        /*super.renderList(guiGraphics, mouseX, mouseY, partialTick);
        *///?}
    }


    protected int mcScrollbarX() {
        //? if >=1.21.4 {
        return super.scrollBarX();
        //?} else {
        /*return super.getScrollbarPosition();
        *///?}
    }

    protected final int mcEntryHeight() {
        //? if >=1.21.9 {
        return this.defaultEntryHeight;
        //?} else {
        /*return this.itemHeight;
        *///?}
    }

    // 1.21.9 dropped the header band
    protected final int mcListHeaderHeight() {
        //? if >=1.21.9 {
        return 0;
        //?} else {
        /*return this.headerHeight;
        *///?}
    }

    protected final void mcRenderRow(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick,
                                     int index, int left, int top, int rowWidth, int rowHeight) {
        //? if >=1.21.9 {
        E entry = this.children().get(index);
        int slotHeight = entry.getHeight();
        entry.setX(left);
        entry.setY(top);
        entry.setWidth(rowWidth);
        entry.setHeight(rowHeight);
        //? if >=26.1 {
        extractItem(guiGraphics, mouseX, mouseY, partialTick, entry);
        //?} else {
        /*renderItem(guiGraphics, mouseX, mouseY, partialTick, entry);
        *///?}
        entry.setHeight(slotHeight);
        //?} else {
        /*renderItem(guiGraphics, mouseX, mouseY, partialTick, index, left, top, rowWidth, rowHeight);
        *///?}
    }

    public boolean mcMouseClicked(double mouseX, double mouseY, int button, int modifiers, boolean doubleClick) {
        //? if >=1.21.9 {
        return super.mouseClicked(McGuiInput.mouseButtonEvent(mouseX, mouseY, button, modifiers), doubleClick);
        //?} else {
        /*return super.mouseClicked(mouseX, mouseY, button);
        *///?}
    }

    public boolean mcMouseReleased(double mouseX, double mouseY, int button, int modifiers) {
        //? if >=1.21.9 {
        return super.mouseReleased(McGuiInput.mouseButtonEvent(mouseX, mouseY, button, modifiers));
        //?} else {
        /*return super.mouseReleased(mouseX, mouseY, button);
        *///?}
    }

    public boolean mcMouseDragged(double mouseX, double mouseY, int button, int modifiers,
                                  double dragX, double dragY) {
        //? if >=1.21.9 {
        return super.mouseDragged(McGuiInput.mouseButtonEvent(mouseX, mouseY, button, modifiers), dragX, dragY);
        //?} else {
        /*return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        *///?}
    }

    protected final double mcScrollValue() {
        //? if >=1.21.4 {
        return scrollAmount();
        //?} else {
        /*return getScrollAmount();
        *///?}
    }

    protected final int mcMaxScroll() {
        //? if >=1.21.4 {
        return maxScrollAmount();
        //?} else {
        /*return getMaxScroll();
        *///?}
    }

    protected void mcScrollStateUpdated(double mouseX, double mouseY, int button) {
    }

    protected boolean mcMouseScrolled(double mouseX, double mouseY, double verticalAmount) {
        //? if >=1.20.2 {
        return super.mouseScrolled(mouseX, mouseY, 0, verticalAmount);
        //?} else {
        /*return super.mouseScrolled(mouseX, mouseY, verticalAmount);
        *///?}
    }

    public void mcSetRenderTopAndBottom(boolean render) {
        //? if <1.20.2 {
        /*super.setRenderTopAndBottom(render);
        *///?}
    }

    public void mcSetRenderSelection(boolean render) {
        //? if <1.20.2 {
        /*super.setRenderSelection(render);
        *///?}
    }

    // 1.20.5 dropped the flag, the background moved to renderListBackground
    public void mcSetRenderBackground(boolean render) {
        //? if <1.20.5 {
        /*super.setRenderBackground(render);
        *///?}
    }

    protected void mcUpdateNarration(NarrationElementOutput narrationElementOutput) {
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

    //? if >=26.1 {
    @Override
    protected final void extractListItems(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderRows(guiGraphics, mouseX, mouseY, partialTick);
    }
    //?} elif >=1.20.5 {
    /*@Override
    protected final void renderListItems(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderRows(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    protected final void renderList(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        mcRenderRows(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?}

    //? if <1.20.2 {
    /*@Override
    protected void renderBackground(GuiGraphics guiGraphics) {
    }
    *///?}

    //? if >=1.20.3 {
    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        mcUpdateNarration(narrationElementOutput);
    }
    //?} else {
    /*@Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {
        mcUpdateNarration(narrationElementOutput);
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

    //? if >=1.21.9 {
    @Override
    public final boolean updateScrolling(MouseButtonEvent event) {
        boolean scrollingNow = super.updateScrolling(event);
        mcScrollStateUpdated(event.x(), event.y(), event.button());
        return scrollingNow;
    }

    //? if >=26.1 {
    @Override
    protected void extractItem(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick, E entry) {
        entry.rowIndex = this.children().indexOf(entry);
        super.extractItem(guiGraphics, mouseX, mouseY, partialTick, entry);
    }
    //?} else {
    /*@Override
    protected void renderItem(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, E entry) {
        entry.rowIndex = this.children().indexOf(entry);
        super.renderItem(guiGraphics, mouseX, mouseY, partialTick, entry);
    }
    *///?}

    @Override
    public final boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return mcMouseClicked(event.x(), event.y(), event.button(), event.modifiers(), doubleClick);
    }

    @Override
    public final boolean mouseReleased(MouseButtonEvent event) {
        return mcMouseReleased(event.x(), event.y(), event.button(), event.modifiers());
    }

    @Override
    public final boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return mcMouseDragged(event.x(), event.y(), event.button(), event.modifiers(), dragX, dragY);
    }
    //?} elif >=1.21.4 {
    /*@Override
    public final boolean updateScrolling(double mouseX, double mouseY, int button) {
        boolean scrollingNow = super.updateScrolling(mouseX, mouseY, button);
        mcScrollStateUpdated(mouseX, mouseY, button);
        return scrollingNow;
    }
    *///?} else {
    /*@Override
    protected final void updateScrollingState(double mouseX, double mouseY, int button) {
        super.updateScrollingState(mouseX, mouseY, button);
        mcScrollStateUpdated(mouseX, mouseY, button);
    }
    *///?}

    //? if <1.21.9 {
    /*@Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        return McGuiInput.trackDoubleClick(this, button, doubleClick ->
                mcMouseClicked(mouseX, mouseY, button, McGuiInput.currentModifiers(), doubleClick));
    }

    @Override
    public final boolean mouseReleased(double mouseX, double mouseY, int button) {
        return mcMouseReleased(mouseX, mouseY, button, McGuiInput.currentModifiers());
    }

    @Override
    public final boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return mcMouseDragged(mouseX, mouseY, button, McGuiInput.currentModifiers(), dragX, dragY);
    }
    *///?}

    //? if >=1.20.2 {
    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY,
                                       double scrollX, double scrollY) {
        return mcMouseScrolled(mouseX, mouseY, scrollY);
    }
    //?} else {
    /*@Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        return mcMouseScrolled(mouseX, mouseY, scrollY);
    }
    *///?}


}
