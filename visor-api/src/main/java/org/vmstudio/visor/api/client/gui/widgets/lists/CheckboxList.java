package org.vmstudio.visor.api.client.gui.widgets.lists;

import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.GuiTexture;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoCheckboxList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.compatibility.multiversion.gui.widget.types.McSelectionList;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import org.vmstudio.visor.api.compatibility.multiversion.render.pipeline.McGlState;

public class CheckboxList extends McSelectionList<CheckboxList.CheckboxEntry> {


    private final int paddingTop;
    private final int paddingLeft;
    private final int paddingCheckbox;
    private final int scrollBarWidth;

    @Getter
    private final WidgetInfoCheckboxList widgetInfo;

    private final Consumer<CheckboxEntry> onChanged;

    private final Map<String, CheckboxEntry> entriesMap = new HashMap<>();

    private Map<String, String> rawEntries;
    private Map<String, Boolean> rawEntriesState;


    private long lastDragCall = -1;

    public CheckboxList(@NotNull WidgetInfoCheckboxList widgetInfo,
                        @NotNull Map<String, String> rawEntries,
                        @NotNull List<String> selectedEntries,
                        @Nullable Consumer<CheckboxEntry> onChanged) {
        super(Minecraft.getInstance(),
                widgetInfo.getWidth(),
                widgetInfo.getHeight(),
                widgetInfo.getX(),
                widgetInfo.getY(),
                widgetInfo.getItemHeight()
        );

        this.widgetInfo = widgetInfo;

        this.paddingTop = widgetInfo.getPaddingTop();
        this.paddingLeft = widgetInfo.getPaddingLeft();
        this.paddingCheckbox = widgetInfo.getPaddingCheckbox();
        this.scrollBarWidth = widgetInfo.getScrollBarWidth();

        this.onChanged = onChanged;


        this.mcSetRenderTopAndBottom(false);
        this.mcSetRenderBackground(false);
        this.mcSetRenderSelection(false);

        resetEntries(rawEntries, selectedEntries);
    }


    @Override
    public void mcRenderContents(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.hovered = this.isMouseOver(mouseX, mouseY) ? this.getEntryAtPosition(mouseX, mouseY) : null;
        if (VisorAPI.clientState().stateMode().isActive()
                && scrolling
                && lastDragCall + 200 < System.currentTimeMillis()) {
            scrolling = false;
            lastDragCall = -1;
        }

        this.enableScissor(guiGraphics);
        this.mcRenderRows(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.disableScissor();

        int scrollX = this.mcScrollbarX();

        int maxScroll = this.mcMaxScroll();
        if (maxScroll > 0) {
            int trackTop = mcListTop() + this.paddingTop;
            int trackBottom = mcListBottom() - this.paddingTop;
            int viewH = trackBottom - trackTop;

            int thumbH = (int)(viewH * (float)viewH / ((float)viewH + maxScroll));
            thumbH = Mth.clamp(thumbH, 32, viewH - 8);

            int thumbY = trackTop
                    + (int)(this.mcScrollValue() * (viewH - thumbH) / (float)maxScroll);
            var scrollBarTex = scrolling
                    ? widgetInfo.getTextureScrollBarActive()
                    : widgetInfo.getTextureScrollBar();
            scrollBarTex.blit(
                    guiGraphics,
                    scrollX, thumbY,
                    scrollBarWidth, thumbH
            );
        }

        McGlState.disableBlend();
    }

    @Override
    protected void mcRenderRows(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        int i = this.getRowLeft();
        int j = this.getRowWidth();
        int k = mcEntryHeight() - paddingTop;
        int l = this.getItemCount();

        for(int m = 0; m < l; ++m) {
            int n = this.getRowTop(m);
            int o = this.getRowBottom(m);
            if (o >= mcListTop() && n <= mcListBottom()) {
                this.mcRenderRow(guiGraphics, mouseX, mouseY, partialTick, m, i, n, j, k);
            }
        }

    }

    public void filterEntries(
            @NotNull Function<Map.Entry<String, String>, Boolean> filter
    ){
        this.clearEntries();
        entriesMap.clear();
        setScrollAmount(0);
        for(var entry : rawEntries.entrySet()){
            //filtering
            if(!filter.apply(entry)){
                continue;
            }
            //passed
            var checkboxEntry = new CheckboxEntry(
                    entry.getKey(),
                    Component.literal(entry.getValue()),
                    rawEntriesState.get(entry.getKey())
            );
            this.addEntry(
                    checkboxEntry
            );
            entriesMap.put(checkboxEntry.id, checkboxEntry);
        }
    }

    public void resetEntries(@NotNull Map<String, String> rawEntries,
                             @NotNull List<String> selectedEntries){

        clearEntries();
        entriesMap.clear();
        setScrollAmount(0);
        for(var entry : rawEntries.entrySet()){
            var checkboxEntry = new CheckboxEntry(
                    entry.getKey(),
                    Component.literal(entry.getValue()),
                    selectedEntries.contains(entry.getKey())
            );
            this.addEntry(
                    checkboxEntry
            );
            entriesMap.put(checkboxEntry.id, checkboxEntry);
        }
        this.rawEntries = rawEntries;
        this.rawEntriesState = new HashMap<>();
        for(var id : rawEntries.keySet()){
            rawEntriesState.put(
                    id,
                    selectedEntries.contains(id)
            );
        }
    }

    public void changeSelectedAll(boolean flag){
        for(var entry : children()){
            entry.setSelected(flag);
        }
    }



    public boolean isAllSelected(){
        for(var entry : rawEntriesState.entrySet()){
            if(!entry.getValue()) {
                return false;
            }
        }
        return true;
    }
    public boolean isAllNotSelected(){
        for(var entry : rawEntriesState.entrySet()){
            if(entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    public @Nullable CheckboxEntry getEntry(@NotNull String id){
        return entriesMap.get(id);
    }

    public List<CheckboxList.CheckboxEntry> getSelectedEntries(){
        return children().stream()
                .filter(it->it.selected)
                .toList();
    }

    public List<String> getSelectedEntriesId(){
        return children().stream()
                .filter(it->it.selected)
                .map(it->it.id)
                .toList();
    }

    public List<String> getEntriesId(){
        return children().stream()
                .map(it->it.id)
                .toList();
    }

    public void scrollTo(@NotNull CheckboxEntry entry) {
        int maxScroll = this.mcMaxScroll();
        if (maxScroll <= 0) {
            return;
        }
        int idx = this.children().indexOf(entry);
        if (idx < 0) {
            return;
        }
        double desired = (double)idx * mcEntryHeight();
        this.setScrollAmount(desired);
    }

    @Override
    protected @Nullable CheckboxEntry getEntryAtPosition(double mouseX, double mouseY) {
        int i = this.getRowWidth() / 2;
        int j = mcListLeft() + this.width / 2;
        int k = j - i;
        int l = j + i;
        int m = Mth.floor(mouseY - (double)mcListTop()) - mcListHeaderHeight() + (int)this.mcScrollValue() - 4;
        int n = m / mcEntryHeight();
        var entry = mouseX < (double)this.mcScrollbarX()
                && mouseX >= (double)k
                && mouseX <= (double)l && n >= 0
                && m >= 0
                && n < this.getItemCount()
                ? this.children().get(n)
                : null;
        if(entry == null){
            return null;
        }
        if(!entry.isCheckboxHovered(mouseX, mouseY)){
            return null;
        }
        return entry;
    }

    @Override
    protected void mcScrollStateUpdated(double mouseX, double mouseY, int button) {
        if(scrolling){
            lastDragCall = System.currentTimeMillis();
        }
    }

    @Override
    public boolean mcMouseDragged(double mouseX, double mouseY, int button, int modifiers, double dragX, double dragY) {
        if(scrolling) {
            lastDragCall = System.currentTimeMillis();
        }
        return super.mcMouseDragged(mouseX, mouseY, button, modifiers, dragX, dragY);
    }

    @Override
    public boolean mcMouseReleased(double mouseX, double mouseY, int button, int modifiers) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            this.scrolling = false;
        }
        return super.mcMouseReleased(mouseX, mouseY, button, modifiers);
    }


    @Override
    protected int mcScrollbarX() {
        return mcListLeft() + this.width
                - (scrollBarWidth + 2)  - paddingCheckbox;
    }

    @Override
    public int getRowWidth() {
        return this.width
                - (scrollBarWidth)
                - paddingLeft * 2;
    }

    @Override
    public int getRowLeft() {
        return mcListLeft() + paddingLeft;
    }

    @Override
    public int getRowTop(int index) {
        return mcListTop() + paddingTop - (int)this.mcScrollValue() + index * mcEntryHeight() + mcListHeaderHeight();
    }

    @Override
    public int getRowBottom(int index) {
        return super.getRowBottom(index) - paddingTop;
    }

    @Override
    protected void mcUpdateNarration(@NotNull NarrationElementOutput narrationElementOutput) {

    }

    @Override
    public void setSelected(@Nullable CheckboxList.CheckboxEntry entry) {
        if(entry == null){
            return;
        }
        entry.setSelected(!entry.selected);
    }
    public void setSelected(@NotNull String id) {
        var entry = getEntry(id);
        if(entry == null){
            return;
        }
        setSelected(entry);
    }

    public void playSelectedSound(SoundManager handler) {
        handler.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Environment(EnvType.CLIENT)
    public class CheckboxEntry extends Entry<CheckboxEntry> {
        @Getter
        private final String id;
        private final Component label;

        @Getter
        private boolean selected;

        private GuiTexture checkboxTex = widgetInfo.getTextureCheckbox();

        public CheckboxEntry(String id, Component label, boolean selected) {
            this.id = id;
            this.label = label;
            this.selected = selected;
        }


        @Override
        protected void mcRenderRow(@NotNull GuiGraphicsExtractor guiGraphics,
                                   int index,
                                   int top, int left,
                                   int rowWidth, int rowHeight,
                                   int mouseX, int mouseY,
                                   boolean hovering,
                                   float fractionalTick
        ) {

            if(selected){
                checkboxTex = widgetInfo.getTextureCheckboxHoveredSelected();
                if(!hovering || checkboxTex == null){
                    checkboxTex = widgetInfo.getTextureCheckboxSelected();
                }
            } else if (hovering) {
                checkboxTex =  widgetInfo.getTextureCheckboxHovered();
            }else{
                checkboxTex = widgetInfo.getTextureCheckbox();
            }

            Font font = CheckboxList.this.minecraft.font;
            String text = label.getString();

            int cbSize = rowHeight;

            int iconX;
            int textX;
            int textMaxWidth;

            if (widgetInfo.isCheckboxLeftSided()) {
                iconX = getRowLeft() + paddingCheckbox;
                textX = iconX + cbSize + paddingCheckbox;
                textMaxWidth = rowWidth - (textX - getRowLeft()) - paddingCheckbox;
            } else {
                textX = getRowLeft() + paddingCheckbox;
                iconX = getRowLeft() + rowWidth - paddingCheckbox - cbSize;
                textMaxWidth = iconX - textX - paddingCheckbox;
            }

            int iconY = top;

            checkboxTex.blit(
                    guiGraphics,
                    iconX, iconY,
                    cbSize, cbSize
            );

            int textY = top + (rowHeight - font.lineHeight) / 2;
            int textMaxHeight = rowHeight - (rowHeight - font.lineHeight) / 2;
            int color  = widgetInfo.getTextColor().asInt();

            widgetInfo.getTextureEntry().blit(
                    guiGraphics,
                    textX, top,
                    textMaxWidth, rowHeight
            );

            GuiHelper.renderScalableText(
                    guiGraphics,
                    font, text,
                    color,
                    textX+4, textY,
                    textMaxWidth-8, textMaxHeight,
                    true
            );
        }


        public void setSelected(boolean flag){
            if(selected == flag){
                return;
            }
            selected = flag;
            CheckboxList.this.rawEntriesState.put(
                    id, selected
            );

            if(onChanged != null) {
                onChanged.accept(this);
            }
        }

        public boolean isCheckboxHovered(double mouseX, double mouseY) {
            int idx = CheckboxList.this.children().indexOf(this);
            if (idx < 0) return false;

            int rowTop = CheckboxList.this.getRowTop(idx);
            int rowWidth = CheckboxList.this.getRowWidth();

            int cbSize = mcEntryHeight() - paddingTop;

            int iconX;
            if (widgetInfo.isCheckboxLeftSided()) {
                iconX = getRowLeft() + paddingCheckbox;
            } else {
                iconX = getRowLeft() + rowWidth - paddingCheckbox - cbSize;
            }
            int iconY = rowTop;

            return mouseX >= iconX && mouseX <= iconX + cbSize
                    && mouseY >= iconY && mouseY <= iconY + cbSize;
        }


        @Override
        public boolean mcMouseClicked(double mouseX, double mouseY, int button, int modifiers, boolean doubleClick) {
            if(button == InputConstants.MOUSE_BUTTON_LEFT){
                CheckboxList.this.playSelectedSound(Minecraft.getInstance().getSoundManager());
                return true;
            }
            return false;
        }

    }
}
