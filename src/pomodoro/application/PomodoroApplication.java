package pomodoro.application;

import pomodoro.domain.PomodoroMode;
import pomodoro.domain.PomodoroTimer;
import pomodoro.persistence.PropertiesModeTimeStore;

import java.io.IOException;
import java.util.Objects;

public final class PomodoroApplication {
    private final PomodoroTimer timer;
    private final PropertiesModeTimeStore timeStore;
    private String persistenceError;
    private boolean persistenceLoadFailed;

    public PomodoroApplication() {
        this(new PropertiesModeTimeStore());
    }

    public PomodoroApplication(PropertiesModeTimeStore timeStore) {
        this.timeStore = Objects.requireNonNull(timeStore, "timeStore");
        PropertiesModeTimeStore.Totals totals;
        try {
            totals = timeStore.load();
        } catch (IOException | IllegalArgumentException exception) {
            totals = new PropertiesModeTimeStore.Totals(0L, 0L);
            persistenceError = "Не удалось прочитать сохранённое время";
            persistenceLoadFailed = true;
        }
        timer = new PomodoroTimer(totals.focusSeconds(), totals.breakSeconds());
    }

    public State state(long nowNanos) {
        return new State(
                timer.mode(),
                timer.totalSeconds(),
                timer.secondsLeft(nowNanos),
                timer.trackedSeconds(PomodoroMode.FOCUS, nowNanos),
                timer.trackedSeconds(PomodoroMode.BREAK, nowNanos),
                timer.isRunning());
    }

    public void selectMode(PomodoroMode mode) {
        timer.selectMode(mode);
    }

    public void toggle(long nowNanos) {
        if (timer.isRunning()) {
            timer.pause(nowNanos);
        } else {
            timer.start(nowNanos);
        }
        saveTotals(nowNanos);
    }

    public PomodoroMode tick(long nowNanos) {
        PomodoroMode completedMode = timer.tick(nowNanos);
        saveTotals(nowNanos);
        return completedMode;
    }

    public void reset(long nowNanos) {
        timer.reset(nowNanos);
        saveTotals(nowNanos);
    }

    public void resetAll() {
        timer.resetAll();
        persistenceLoadFailed = false;
        try {
            timeStore.save(0L, 0L);
            persistenceError = null;
        } catch (IOException exception) {
            persistenceError = "Не удалось сохранить статистику";
        }
    }

    public String persistenceError() {
        return persistenceError;
    }

    private void saveTotals(long nowNanos) {
        if (persistenceLoadFailed) {
            return;
        }
        try {
            timeStore.save(
                    timer.trackedSeconds(PomodoroMode.FOCUS, nowNanos),
                    timer.trackedSeconds(PomodoroMode.BREAK, nowNanos));
            persistenceError = null;
        } catch (IOException exception) {
            persistenceError = "Не удалось сохранить статистику";
        }
    }

    public static final class State {
        private final PomodoroMode mode;
        private final int totalSeconds;
        private final int secondsLeft;
        private final long focusSeconds;
        private final long breakSeconds;
        private final boolean running;

        private State(
                PomodoroMode mode,
                int totalSeconds,
                int secondsLeft,
                long focusSeconds,
                long breakSeconds,
                boolean running) {
            this.mode = mode;
            this.totalSeconds = totalSeconds;
            this.secondsLeft = secondsLeft;
            this.focusSeconds = focusSeconds;
            this.breakSeconds = breakSeconds;
            this.running = running;
        }

        public PomodoroMode mode() {
            return mode;
        }

        public int totalSeconds() {
            return totalSeconds;
        }

        public int secondsLeft() {
            return secondsLeft;
        }

        public long focusSeconds() {
            return focusSeconds;
        }

        public long breakSeconds() {
            return breakSeconds;
        }

        public boolean isRunning() {
            return running;
        }
    }
}
