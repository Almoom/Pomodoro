package pomodoro.domain;

import java.util.Objects;

public final class PomodoroTimer {
    private PomodoroMode mode = PomodoroMode.FOCUS;
    private long remainingNanos = durationNanos(mode);
    private long deadlineNanos;
    private boolean running;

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
        if (remainingNanos == 0) {
            remainingNanos = durationNanos(mode);
        }
        deadlineNanos = nowNanos + remainingNanos;
        running = true;
    }

    public void pause(long nowNanos) {
        if (!running) {
            return;
        }
        remainingNanos = Math.max(0L, deadlineNanos - nowNanos);
        running = false;
    }

    public void reset() {
        running = false;
        remainingNanos = durationNanos(mode);
    }

    public PomodoroMode tick(long nowNanos) {
        if (!running || deadlineNanos > nowNanos) {
            return null;
        }
        PomodoroMode completedMode = mode;
        mode = mode.next();
        remainingNanos = durationNanos(mode);
        running = false;
        return completedMode;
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
