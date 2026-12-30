package org.vmstudio.visor.core.client.debug.info;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class DebugRows {

    @Getter
    private final List<Section> sections = new ArrayList<>();

    public static @NotNull DebugRows of(@NotNull DebugInfo info) {
        DebugRows rows = new DebugRows();
        try {
            info.collect(rows);
        } catch (RuntimeException | LinkageError e) {
            rows.section("Failed").alert(info.getTitle(), e.toString());
        }
        return rows;
    }

    public static @NotNull String format(@NotNull String format, Object... args) {
        return String.format(Locale.ROOT, format, args);
    }

    public @NotNull DebugRows section(@NotNull String title) {
        sections.add(new Section(title, new ArrayList<>()));
        return this;
    }

    public @NotNull DebugRows row(@NotNull String label, @NotNull Object value) {
        return add(label, value, false);
    }

    public @NotNull DebugRows alert(@NotNull String label, @NotNull Object value) {
        return add(label, value, true);
    }

    public @NotNull DebugRows add(@NotNull String label, @NotNull Object value, boolean highlightRed) {
        sections.get(sections.size() - 1).rows()
                .add(new Row(label, String.valueOf(value), highlightRed));
        return this;
    }



    public record Row(String label, String value, boolean highlightRed) { }
    public record Section(String title, List<Row> rows) { }
}
