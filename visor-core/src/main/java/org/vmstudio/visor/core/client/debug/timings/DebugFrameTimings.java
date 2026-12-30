package org.vmstudio.visor.core.client.debug.timings;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class DebugFrameTimings {
    public static final int WINDOW_SECONDS = 10;
    private static final long WINDOW_NANOS = TimeUnit.SECONDS.toNanos(WINDOW_SECONDS);


    private final ArrayDeque<Frame> frames = new ArrayDeque<>();
    private Map<DebugFramePart, Long> parts = new EnumMap<>(DebugFramePart.class);

    @Getter
    private long displayPeriod;
    private long displayTime;

    private long startedAt;
    private long partStartedAt;


    public void partEnded(@NotNull DebugFramePart part) {
        long now = System.nanoTime();
        parts.merge(part, now - partStartedAt, Long::sum);
        partStartedAt = now;
    }

    public void waitStarted() {
        partEnded(DebugFramePart.HANDOVER);
    }

    public void waitEnded(long newDisplayTime, long newDisplayPeriod) {
        long now = System.nanoTime();
        long gap = newDisplayTime - displayTime;
        // a longer gap is a pause on VR side
        if (displayTime != 0 && gap <= WINDOW_NANOS) {
            frames.addLast(new Frame(now, partStartedAt - startedAt, gap, parts));
        }
        while (!frames.isEmpty() && now - frames.peekFirst().endedAt() > WINDOW_NANOS) {
            frames.removeFirst();
        }

        displayTime = newDisplayTime;
        displayPeriod = newDisplayPeriod;
        parts = new EnumMap<>(DebugFramePart.class);
        startedAt = now;
        partStartedAt = now;
    }

    public @NotNull Collection<Frame> getFrames() {
        return Collections.unmodifiableCollection(frames);
    }

    public record Frame(long endedAt, long workNanos, long shownNanos, Map<DebugFramePart, Long> parts) {
        public int headsetFrames(float refreshRate) {
            return Math.max(1, Math.round(shownNanos * refreshRate / 1.0e9f));
        }
    }
}
