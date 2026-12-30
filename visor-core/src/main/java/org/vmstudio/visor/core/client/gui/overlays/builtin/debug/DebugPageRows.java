package org.vmstudio.visor.core.client.gui.overlays.builtin.debug;

import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.core.client.debug.info.DebugInfo;
import org.vmstudio.visor.core.client.debug.info.DebugRows;

public abstract class DebugPageRows extends DebugPage {

    // Public Constants
    public static final int LABEL_COLOR = 0xFFA8B0B8;

    // State Fields
    private final DebugInfo info;

    protected DebugPageRows(@NotNull String id, @NotNull DebugInfo info, int bottomSpace) {
        super(id, 11, bottomSpace);
        this.info = info;
    }

    @Override
    protected void refresh(@NotNull DebugColumn left, @NotNull DebugColumn right) {
        for (DebugRows.Section section : DebugRows.of(info).getSections()) {
            boolean leftShorter = left.getEntries().size() <= right.getEntries().size();
            (leftShorter ? left : right).addSection(section);
        }
    }
}
