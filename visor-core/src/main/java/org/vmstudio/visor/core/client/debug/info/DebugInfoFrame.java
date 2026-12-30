package org.vmstudio.visor.core.client.debug.info;

import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.compatibility.ShaderCompatHelper;
import org.vmstudio.visor.core.client.ClientContext;
import org.vmstudio.visor.core.client.VisorState;
import org.vmstudio.visor.core.client.provider.openxr.XrProvider;
import org.vmstudio.visor.core.client.debug.timings.DebugFramePart;
import org.vmstudio.visor.core.client.debug.timings.DebugFrameTimings;
import org.vmstudio.visor.core.client.render.VRRenderState;
import org.vmstudio.visor.extensions.client.WindowExtension;

import java.util.Collection;
import java.util.LongSummaryStatistics;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;

import static org.vmstudio.visor.core.client.VisorClientImpl.MC;

public class DebugInfoFrame implements DebugInfo {

    @Override
    public @NotNull String getTitle() {
        return "Frame";
    }

    @Override
    public void collect(@NotNull DebugRows rows) {
        rows.section("Headset");
        if (VisorState.get().isNotActive()) {
            rows.alert("VR", "not active");
            return;
        }

        var renderer = ClientContext.renderer;
        Collection<DebugFrameTimings.Frame> frames = renderer.getFrameTimings().getFrames();
        if (!frames.isEmpty()) {
            float refreshRate = ((XrProvider) ClientContext.visor.getVrProvider()).queryRefreshRate();
            rows.row("Headset frames", DebugRows.format("%.0f per second, %s each", refreshRate, millis(1.0e9 / refreshRate)));

            long lastSecond = System.nanoTime() - 1_000_000_000L;
            rows.row("Game frames", frames.stream().filter(it -> it.endedAt() > lastSecond).count() + " per second");

            int headsetFrames = frames.stream().mapToInt(it -> it.headsetFrames(refreshRate)).sum();
            rows.add("Frames filled by the headset", DebugRows.format("%d of %d in %d s",
                    headsetFrames - frames.size(), headsetFrames, DebugFrameTimings.WINDOW_SECONDS
            ), headsetFrames > 2.5 * frames.size());
        }

        var eyeTarget = renderer.mainTarget.getTarget();
        rows.row("Headset picture", renderer.getResolutionWidth() + " x " + renderer.getResolutionHeight());
        rows.row("Rendered eye", DebugRows.format("%d x %d, %.0f %%",
                eyeTarget.width, eyeTarget.height, VRClientSettings.getRenderScaleFactor() * 100
        ));
        var window = (WindowExtension) (Object) MC.getWindow();
        rows.row("Desktop window", window.visor$mcScreenWidth() + " x " + window.visor$mcScreenHeight());
        rows.row("Views", VRRenderState.getActivePasses().stream()
                .map(VRRenderPass::name)
                .collect(Collectors.joining(", ")));
        rows.row("Shader pack", ShaderCompatHelper.isShaderActive() ? "on" : "off");

        rows.section("Time per game frame, average / worst");
        if (frames.isEmpty()) {
            rows.row("Frames", "none yet");
            return;
        }
        addTimes(rows, "Whole frame", frames, DebugFrameTimings.Frame::workNanos);
        for (DebugFramePart part : DebugFramePart.values()) {
            addTimes(rows, part.getLabel(), frames, it -> it.parts().getOrDefault(part, 0L));
        }
    }

    private static void addTimes(DebugRows rows, String label,
                                 Collection<DebugFrameTimings.Frame> frames,
                                 ToLongFunction<DebugFrameTimings.Frame> nanos) {
        LongSummaryStatistics times = frames.stream().mapToLong(nanos).summaryStatistics();
        rows.row(label, millis(times.getAverage()) + " / " + millis(times.getMax()));
    }

    private static String millis(double nanos) {
        return DebugRows.format("%.1f ms", nanos / 1.0e6);
    }
}
