package org.vmstudio.visor.core.client.debug;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.common.utils.LoggerUtils;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.debug.info.DebugInfo;
import org.vmstudio.visor.core.client.debug.info.DebugInfoFrame;
import org.vmstudio.visor.core.client.debug.info.DebugInfoSystem;
import org.vmstudio.visor.core.client.debug.info.DebugInfoTracking;
import org.vmstudio.visor.core.client.debug.info.DebugRows;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

/**
 * Text file for a bug report, saved next to the logs
 */
public final class DebugReport {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");

    private static final List<DebugInfo> INFOS = List.of(
            new DebugInfoSystem(), new DebugInfoFrame(), new DebugInfoTracking()
    );

    private DebugReport() {
    }

    /**
     * @return what to tell the player about it
     */
    public static @NotNull Component save(@Nullable Throwable error) {
        String time = LocalDateTime.now().format(TIME);
        Path file = MC.gameDirectory.toPath().resolve("logs").resolve("visor-report-" + time + ".txt");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, write(time, error));
        } catch (IOException e) {
            LoggerUtils.printError(e);
            return Component.translatable("visor.debug.report.failed");
        }
        return Component.translatable("visor.debug.report.saved", file.getFileName().toString());
    }

    private static String write(String time, @Nullable Throwable error) {
        StringWriter text = new StringWriter();
        PrintWriter out = new PrintWriter(text);

        out.println("Visor report " + time);
        for (DebugInfo info : INFOS) {
            out.println();
            out.println("==== " + info.getTitle() + " ====");
            for (DebugRows.Section section : DebugRows.of(info).getSections()) {
                out.println("-- " + section.title());
                section.rows().forEach(it ->
                        out.println((it.highlightRed() ? "! " : "  ") + it.label() + ": " + it.value()));
            }
        }

        if (ClientContext.settingsManager != null) {
            out.println();
            out.println("==== Changed settings ====");
            ClientContext.settingsManager.getChangedOptions()
                    .forEach((key, value) -> out.println("  " + key + ": " + value));
        }

        if (error != null) {
            out.println();
            out.println("==== Error ====");
            error.printStackTrace(out);
        }
        return text.toString();
    }
}
