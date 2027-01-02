package org.vmstudio.visor.core.client.gui.overlays.builtin.itempose;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.gui.overlays.options.OptionTextures;
import org.vmstudio.visor.api.client.gui.widgets.EditBoxImaged;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoEditBox;
import org.vmstudio.visor.api.client.gui.widgets.info.WidgetInfoWidgetSetList;
import org.vmstudio.visor.api.client.gui.widgets.lists.WidgetSetList;
import org.vmstudio.visor.api.client.gui.widgets.sets.WidgetSet;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiUtils;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.gui.overlays.builtin.settings.VROverlaySettings;

import java.util.Comparator;
import java.util.List;

public class ModifiedItemsWidgetSet implements WidgetSet {
    private final List<ModifiedItemEntry> entries;
    private final EditBoxImaged searchBox;
    private final WidgetSetList list;

    public ModifiedItemsWidgetSet() {
        entries = ClientContext.settingsManager.getItemPoseSettings().getModifiedItems().stream()
                .map(ModifiedItemEntry::new)
                .sorted(Comparator.comparing(ModifiedItemEntry::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
        searchBox = new EditBoxImaged(
                new WidgetInfoEditBox()
                        .pos(120, VROverlayItemPose.MARGIN)
                        .size(100, 18)
                        .setTexture(OptionTextures.GRAY_TEXTURE)
                        .setTextColor(VROverlaySettings.TEXT_COLOR)
                        .setHint(VROverlaySettings.TEXT_FIND.copy().withStyle(ChatFormatting.GRAY))
        );
        searchBox.setResponder(this::search);
        list = new WidgetSetList(
                new WidgetInfoWidgetSetList()
                        .pos(VROverlayItemPose.MARGIN - 4, VROverlayItemPose.CONTENT_Y)
                        .size(234, 98)
                        .setScrollBarWidth(8)
                        .setEntryHeight(23)
                        .setPaddingTop(0),
                () -> {}
        );
        search("");
    }

    private void search(String text) {
        list.clearEntries();
        list.init(entries.stream().filter(it -> it.matchesSearch(text)).toList());
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> initWidgets() {
        return getWidgets();
    }

    @Override
    public <T extends GuiEventListener
            & Renderable
            & NarratableEntry> List<T> getWidgets() {
        return List.of((T) searchBox, (T) list);
    }

    @Override
    public void onTick() {
        McGuiUtils.tickEditBox(searchBox);
        list.onTick();
    }

    @Override
    public void onPreRender(@NotNull GuiGraphicsExtractor guiGraphics,
                            int mouseX, int mouseY,
                            float partialTicks) {
    }
}
