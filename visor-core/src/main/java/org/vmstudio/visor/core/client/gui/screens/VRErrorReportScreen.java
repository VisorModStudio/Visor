package org.vmstudio.visor.core.client.gui.screens;

import org.vmstudio.visor.api.compatibility.multiversion.McMinecraftClient;
import org.vmstudio.visor.api.compatibility.multiversion.util.McClientUtils;
import org.vmstudio.visor.core.client.debug.DebugReport;
import org.vmstudio.visor.core.client.exceptions.VisorException;
import org.vmstudio.visor.api.common.utils.LoggerUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McScreen;
import org.vmstudio.visor.api.compatibility.multiversion.gui.McGuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class VRErrorReportScreen extends McScreen {
    private final String discordUrl;
    private final String logsFolderUrl;

    private final Throwable error;
    private Component saveResult = Component.empty();

    private final Component summary;
    private List<FormattedCharSequence> summaryLines;

    public VRErrorReportScreen(Component title, Throwable t) {
        super(title);
        this.error = t;
        this.discordUrl = Component.translatable("visor.messages.discord_link").getString();
        this.logsFolderUrl = Minecraft.getInstance()
                .gameDirectory
                .toPath()
                .resolve("logs")
                .toUri()
                .toString();

        this.summary = Component.translatable("visor.messages.error.summary");

    }

    @Override
    protected void init() {
        int maxWidth = this.width - 40;
        this.summaryLines = this.font.split(this.summary, maxWidth);

        final int btnH = 20;
        final int gap = 10;
        final int rowCnt = 4;
        final int btnW = Math.min(100, (this.width - 40 - gap * (rowCnt - 1)) / rowCnt);

        int bottomY = this.height - 32;

        int totalW = btnW * rowCnt + gap * (rowCnt - 1);
        int startX = (this.width - totalW) / 2;

        // Back
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.back"),
                        b -> McMinecraftClient.setScreen(new TitleScreen()))
                .size(btnW, btnH)
                .pos(startX, bottomY)
                .build()
        );

        // Open Logs folder
        addRenderableWidget(Button.builder(
                        Component.translatable("visor.button.open_logs"),
                        b -> McClientUtils.openUri(logsFolderUrl))
                .size(btnW, btnH)
                .pos(startX + (btnW + gap), bottomY)
                .build()
        );

        // Discord
        addRenderableWidget(Button.builder(
                        Component.translatable("visor.button.discord"),
                        b -> McClientUtils.openUri(discordUrl))
                .size(btnW, btnH)
                .pos(startX + (btnW + gap) * 2, bottomY)
                .build()
        );

        // Report
        addRenderableWidget(Button.builder(
                        Component.translatable("visor.debug.report.save"),
                        b -> saveResult = DebugReport.save(error))
                .size(btnW, btnH)
                .pos(startX + (btnW + gap) * 3, bottomY)
                .build()
        );
    }

    @Override
    protected void mcRenderContents(@NotNull GuiGraphicsExtractor gfx, int mx, int my, float pt) {
        McGuiGraphics.drawCenteredString(gfx, this.font, this.title, this.width/2, 15, 0xFFFF5555);

        int y = 40;
        for (var line : summaryLines) {
            int lineWidth = this.font.width(line);
            int x = (this.width - lineWidth) / 2;
            McGuiGraphics.drawString(gfx, this.font, line, x, y, 0xFFFFFFFF, false);
            y += this.font.lineHeight;
        }
        McGuiGraphics.drawCenteredString(gfx, this.font, saveResult, this.width / 2, this.height - 46, 0xFFFFFFFF);

        super.mcRenderContents(gfx, mx, my, pt);
    }

    public static void catchError(Throwable t, boolean log) {
        if (log) LoggerUtils.printError(t);

        Component title = (t instanceof VisorException vx)
                ? vx.getTitle()
                : Component.translatable("visor.messages.error.generic");

        McMinecraftClient.schedule(() ->
                McMinecraftClient.setScreen(new VRErrorReportScreen(title, t))
        );
    }
}
