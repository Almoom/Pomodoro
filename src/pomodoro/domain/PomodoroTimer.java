package pomodoro.domain;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

public final class PomodoroTimer {
    private PomodoroMode mode = PomodoroMode.FOCUS;
    private long remainingNanos = durationNanos(mode);
    private long deadlineNanos;
    private long runningSinceNanos;
    private long pausedSinceNanos;
    private boolean paused;
    private long focusNanos;
    private long breakNanos;
    private boolean running;

    public PomodoroTimer(long focusSeconds, long breakSeconds) {
        focusNanos = TimeUnit.SECONDS.toNanos(Math.max(0L, focusSeconds));
        breakNanos = TimeUnit.SECONDS.toNanos(Math.max(0L, breakSeconds));
    }

    public PomodoroMode mode() {
        return mode;
    }

    public int totalSeconds() {
        return mode.durationSeconds();
    }

    public int secondsLeft(long nowNanos) {
        long nanos = remainingNanos(nowNanos);
        return (int) ((nanos + 999_999_999L) / 1_000_000_000L);
    }

    public boolean isRunning() {
        return running;
    }

    public long trackedSeconds(PomodoroMode mode, long nowNanos) {
        Objects.requireNonNull(mode, "mode");
        long totalNanos = mode == PomodoroMode.FOCUS ? focusNanos : breakNanos;
        if (running && this.mode == mode) {
            long activeUntilNanos = Math.min(nowNanos, deadlineNanos);
            totalNanos += Math.max(0L, activeUntilNanos - runningSinceNanos);
        }
        if (paused && mode == PomodoroMode.BREAK) {
            totalNanos += Math.max(0L, nowNanos - pausedSinceNanos);
        }
        return TimeUnit.NANOSECONDS.toSeconds(totalNanos);
    }

    public void selectMode(PomodoroMode mode) {
        if (running) {
            return;
        }
        this.mode = Objects.requireNonNull(mode, "mode");
        remainingNanos = durationNanos(mode);
    }

    public void start(long nowNanos) {
        if (running) {
            return;
        }
        if (paused) {
            breakNanos += Math.max(0L, nowNanos - pausedSinceNanos);
            paused = false;
        }
        if (remainingNanos == 0) {
            remainingNanos = durationNanos(mode);
        }
        deadlineNanos = nowNanos + remainingNanos;
        runningSinceNanos = nowNanos;
        running = true;
    }

    public void pause(long nowNanos) {
        if (!running) {
            return;
        }
        recordActiveTime(nowNanos);
        remainingNanos = Math.max(0L, deadlineNanos - nowNanos);
        running = false;
        pausedSinceNanos = nowNanos;
        paused = true;
    }

    public void reset(long nowNanos) {
        if (running) {
            recordActiveTime(nowNanos);
        } else if (paused) {
            breakNanos += Math.max(0L, nowNanos - pausedSinceNanos);
        }
        paused = false;
        running = false;
        remainingNanos = durationNanos(mode);
    }

    public void resetAll() {
        focusNanos = 0L;
        breakNanos = 0L;
        running = false;
        paused = false;
        remainingNanos = durationNanos(mode);
        deadlineNanos = 0L;
        runningSinceNanos = 0L;
        pausedSinceNanos = 0L;
    }

    public PomodoroMode tick(long nowNanos) {
        if (!running || deadlineNanos > nowNanos) {
            return null;
        }
        PomodoroMode completedMode = mode;
        recordActiveTime(deadlineNanos);
        mode = mode.next();
        remainingNanos = durationNanos(mode);
        running = false;
        return completedMode;
    }

    private void recordActiveTime(long untilNanos) {
        long activeUntilNanos = Math.min(untilNanos, deadlineNanos);
        long elapsedNanos = Math.max(0L, activeUntilNanos - runningSinceNanos);
        if (mode == PomodoroMode.FOCUS) {
            focusNanos += elapsedNanos;
        } else {
            breakNanos += elapsedNanos;
        }
        runningSinceNanos = activeUntilNanos;
    }

    private long remainingNanos(long nowNanos) {
        return running
                ? Math.max(0L, deadlineNanos - nowNanos)
                : remainingNanos;
    }

    private static long durationNanos(PomodoroMode mode) {
        return mode.durationSeconds() * 1_000_000_000L;
    }
}
