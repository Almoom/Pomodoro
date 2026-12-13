package pomodoro.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PomodoroTimerTest {
    @Test
    void resetAllClearsRunningTimerAndKeepsSelectedMode() {
        PomodoroTimer timer = new PomodoroTimer(600L, 300L);
        timer.selectMode(PomodoroMode.BREAK);
        timer.start(1_000_000_000L);

        timer.resetAll();

        assertFalse(timer.isRunning());
        assertEquals(PomodoroMode.BREAK, timer.mode());
        assertEquals(300, timer.secondsLeft(2_000_000_000L));
        assertEquals(0L, timer.trackedSeconds(PomodoroMode.FOCUS, 2_000_000_000L));
        assertEquals(0L, timer.trackedSeconds(PomodoroMode.BREAK, 2_000_000_000L));
    }

    @Test
    void resetAllClearsPausedTimeAndRestoresFullBreak() {
        PomodoroTimer timer = new PomodoroTimer(600L, 300L);
        timer.selectMode(PomodoroMode.BREAK);
        timer.start(1_000_000_000L);
        timer.pause(2_000_000_000L);

        timer.resetAll();

        assertFalse(timer.isRunning());
        assertEquals(PomodoroMode.BREAK, timer.mode());
        assertEquals(300, timer.secondsLeft(2_000_000_000L));
        assertEquals(0L, timer.trackedSeconds(PomodoroMode.FOCUS, 2_000_000_000L));
        assertEquals(0L, timer.trackedSeconds(PomodoroMode.BREAK, 2_000_000_000L));
    }
}
