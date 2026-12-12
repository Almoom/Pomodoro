package pomodoro.domain;

public enum PomodoroMode {
    FOCUS(25 * 60),
    BREAK(5 * 60);

    private final int durationSeconds;

    PomodoroMode(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public int durationSeconds() {
        return durationSeconds;
    }

    public PomodoroMode next() {
        return this == FOCUS ? BREAK : FOCUS;
    }
}
