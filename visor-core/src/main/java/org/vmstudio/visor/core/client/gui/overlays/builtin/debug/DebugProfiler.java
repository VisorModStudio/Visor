package org.vmstudio.visor.core.client.gui.overlays.builtin.debug;

import me.phoenixra.atumvr.api.misc.color.AtumColor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.ResultField;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.client.gui.helpers.GuiHelper;
import org.vmstudio.visor.api.client.gui.widgets.ButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoButtonImaged;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoWidgetSetList;
import org.vmstudio.visor.api.client.gui.widgets.lists.WidgetSetList;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import org.vmstudio.visor.core.client.debug.info.DebugRows;
import org.vmstudio.visor.mixin.client.accessors.MinecraftAccessor;

import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

/**
 * The sections of Minecraft's profiler, a click opens one
 */
public class DebugProfiler extends WidgetSetList {

    // Private Constants
    private static final AtumColor HOVER_COLOR = AtumColor.immutable(255, 255, 255, 50);

    // State Fields
    private String path = "root";

    public DebugProfiler(int posX, int width, int height) {
        super(
                new WidgetInfoWidgetSetList()
                        .pos(posX, VROverlayDebugPanel.HEADER_HEIGHT)
                        .size(width, height)
                        .setEntryHeight(16)
                        .setEntryGap(1)
                        .setPaddingTop(VROverlayDebugPanel.MARGIN)
                        .setPaddingLeft(VROverlayDebugPanel.MARGIN),
                () -> { }
        );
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

    public void refresh() {
        double scroll = getScrollAmount();
        clearEntries();

        ProfileResults results = ((MinecraftAccessor) MC).visor$getFrameProfiler().getResults();
        double frameMillis = results.getNanoDuration() / 1.0e6 / Math.max(1, results.getTickDuration());
        List<ResultField> sections = results.getTimes(path);
        for (int i = 0; i < sections.size(); i++) {
            ResultField section = sections.get(i);
            String time = DebugRows.format("%.2f ms", frameMillis * section.globalPercentage / 100);
            if (i == 0) {
                addOpened(section, time);
            } else {
                addInner(section, time, results);
            }
        }
        setScrollAmount(scroll);
    }

    private void addOpened(ResultField section, String time) {
        int parentEnd = path.lastIndexOf(ProfileResults.PATH_SEPARATOR);
        if (parentEnd < 0) {
            addEntry(new SectionEntry(path, section, time, null));
            return;
        }
        String parent = path.substring(0, parentEnd);
        addEntry(new SectionEntry("< " + path.substring(parentEnd + 1), section, time, () -> open(parent)));
    }

    private void addInner(ResultField section, String time, ProfileResults results) {
        String innerPath = path + ProfileResults.PATH_SEPARATOR + section.name;

        if (results.getTimes(innerPath).size() > 2) {
            addEntry(new SectionEntry(section.name + " >", section, time, () -> open(innerPath)));
        } else {
            addEntry(new SectionEntry(section.name, section, time, null));
        }
    }

    private void open(String newPath) {
        path = newPath;
        setScrollAmount(0);
        refresh();
    }


    private static class SectionEntry extends Entry {
        private final String name;
        private final String time;
        private final int barColor;
        private final double share;

        @Nullable
        private final ButtonImaged button;

        SectionEntry(String name, ResultField section, String time, @Nullable Runnable onClick) {
            super(section.name, () -> { });
            this.name = name;
            this.time = time;
            this.barColor = 0x70000000 | section.getColor() & 0xFFFFFF;
            this.share = section.percentage / 100;
            this.button = onClick == null ? null : new ButtonImaged(
                    new WidgetInfoButtonImaged().setFillColorHovered(HOVER_COLOR),
                    it -> onClick.run()
            );
        }

        @Override
        public void setLocation(int x, int y, int width, int height) {
            super.setLocation(x, y, width, height);
            if (button != null) {
                button.setPosition(x, y);
                button.setWidth(width);
                button.height = height;
            }
        }

        @Override
        public void onPreRender(@NotNull GuiGraphicsExtractor guiGraphics,
                                int mouseX, int mouseY,
                                float partialTicks) {
            guiGraphics.fill(
                    getX(), getY(),
                    getX() + (int) (getWidth() * share), getY() + getHeight(),
                    barColor
            );
            int timeX = getX() + getWidth() - MC.font.width(time) - 4;
            int nameWidth = timeX - getX() - 12;
            GuiHelper.renderScalableText(
                    guiGraphics, MC.font,
                    // some of vanilla's names have too many characters
                    MC.font.plainSubstrByWidth(name, nameWidth * 2),
                    0xFFFFFFFF,
                    getX() + 4, getY() + 4,
                    nameWidth, getHeight() - 4,
                    false
            );
            McGuiGraphics.drawString(
                    guiGraphics, MC.font, time,
                    timeX, getY() + 4,
                    0xFFFFFFFF,
                    false
            );
        }

        @Override
        public <T extends GuiEventListener & Renderable & NarratableEntry> List<T> initWidgets() {
            return getWidgets();
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends GuiEventListener & Renderable & NarratableEntry> List<T> getWidgets() {
            return button == null ? List.of() : List.of((T) button);
        }

        @Override
        public void onTick() {
        }
    }
}
