package pomodoro.application;

import pomodoro.domain.PomodoroMode;
import pomodoro.domain.PomodoroTimer;

import java.util.Objects;

public final class PomodoroApplication {
    private final PomodoroTimer timer;

    public PomodoroApplication() {
        this(new PomodoroTimer());
    }

    public PomodoroApplication(PomodoroTimer timer) {
        this.timer = Objects.requireNonNull(timer, "timer");
    }

    public State state(long nowNanos) {
        return new State(
                timer.mode(),
                timer.totalSeconds(),
                timer.secondsLeft(nowNanos),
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
    }

    public PomodoroMode tick(long nowNanos) {
        return timer.tick(nowNanos);
    }

    public void reset() {
        timer.reset();
    }

    public static final class State {
        private final PomodoroMode mode;
        private final int totalSeconds;
        private final int secondsLeft;
        private final boolean running;

        private State(PomodoroMode mode, int totalSeconds, int secondsLeft, boolean running) {
            this.mode = mode;
            this.totalSeconds = totalSeconds;
            this.secondsLeft = secondsLeft;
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

        public boolean isRunning() {
            return running;
        }
    }
}
