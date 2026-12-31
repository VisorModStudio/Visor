package org.vmstudio.visor.core.client.gui.overlays.builtin.debug;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoWidgetSetList;
import org.vmstudio.visor.api.client.gui.widgets.lists.WidgetSetList;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import org.vmstudio.visor.core.client.debug.info.DebugRows;

import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class DebugColumn extends WidgetSetList {

    // Private Constants
    private static final int LABEL_GAP = 8;

    private static final int VALUE_COLOR = 0xFFFFFFFF;
    private static final int ALERT_COLOR = 0xFFFF6A5A;

    // State Fields
    private final int textWidth;

    DebugColumn(int posX, int width, int height, int lineHeight) {
        super(
                new WidgetInfoWidgetSetList()
                        .pos(posX, VROverlayDebugPanel.HEADER_HEIGHT)
                        .size(width, height)
                        .setEntryHeight(lineHeight)
                        .setEntryGap(0)
                        .setPaddingTop(VROverlayDebugPanel.MARGIN)
                        .setPaddingLeft(VROverlayDebugPanel.MARGIN),
                () -> { }
        );
        textWidth = width - getWidgetInfo().getScrollBarWidth() - 2 * VROverlayDebugPanel.MARGIN;
    }

    // the profiler may lie under an empty column
    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return !getEntries().isEmpty() && super.isMouseOver(mouseX, mouseY);
    }

    @Override
    public void mcRender(@NotNull GuiGraphicsExtractor guiGraphics,
                         int mouseX, int mouseY,
                         float partialTicks) {
        McGuiGraphics.drawManaged(
                guiGraphics,
                () -> super.mcRender(guiGraphics, mouseX, mouseY, partialTicks)
        );
    }

    void addSection(@NotNull DebugRows.Section section) {
        split(section.title(), VROverlayDebugPanel.ACCENT_COLOR)
                .forEach(line -> addLine(line, FormattedCharSequence.EMPTY));
        section.rows().forEach(this::addRow);
        addLine(FormattedCharSequence.EMPTY, FormattedCharSequence.EMPTY);
    }

    public void addText(@NotNull Component text, boolean alignRight) {
        if (text.getString().isEmpty()) {
            addLine(FormattedCharSequence.EMPTY, FormattedCharSequence.EMPTY);
            return;
        }
        for (FormattedCharSequence line : MC.font.split(text, textWidth)) {
            if (alignRight) {
                addLine(FormattedCharSequence.EMPTY, line);
            } else {
                addLine(line, FormattedCharSequence.EMPTY);
            }
        }
    }

    private void addRow(DebugRows.Row row) {
        List<FormattedCharSequence> label = split(row.label(), DebugPageRows.LABEL_COLOR);
        List<FormattedCharSequence> value = split(row.value(), row.highlightRed() ? ALERT_COLOR : VALUE_COLOR);
        if (label.size() == 1 && value.size() == 1
                && MC.font.width(label.get(0)) + LABEL_GAP + MC.font.width(value.get(0)) <= textWidth) {
            addLine(label.get(0), value.get(0));
            return;
        }
        label.forEach(
                line -> addLine(line, FormattedCharSequence.EMPTY)
        );
        value.forEach(
                line -> addLine(FormattedCharSequence.EMPTY, line)
        );
    }

    private void addLine(FormattedCharSequence label, FormattedCharSequence value) {
        addEntry(new Line(String.valueOf(getEntries().size()), label, value));
    }

    private List<FormattedCharSequence> split(String text, int color) {
        return MC.font.split(
                Component.literal(text).withStyle(style -> style.withColor(color)),
                textWidth
        );
    }


    private static class Line extends Entry {
        private final FormattedCharSequence label;
        private final FormattedCharSequence value;

        Line(String id, FormattedCharSequence label, FormattedCharSequence value) {
            super(id, () -> { });
            this.label = label;
            this.value = value;
        }

        @Override
        public void onPreRender(@NotNull GuiGraphicsExtractor guiGraphics,
                                int mouseX, int mouseY,
                                float partialTicks) {
            McGuiGraphics.drawString(
                    guiGraphics, MC.font, label,
                    getX(), getY(),
                    0xFFFFFFFF,
                    false
            );
            McGuiGraphics.drawString(
                    guiGraphics, MC.font, value,
                    getX() + getWidth() - MC.font.width(value), getY(),
                    0xFFFFFFFF,
                    false
            );
        }

        @Override
        public <T extends GuiEventListener & Renderable & NarratableEntry> List<T> initWidgets() {
            return List.of();
        }

        @Override
        public <T extends GuiEventListener & Renderable & NarratableEntry> List<T> getWidgets() {
            return List.of();
        }

        @Override
        public void onTick() {
        }
    }
}
