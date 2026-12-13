package pomodoro.presentation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pomodoro.application.PomodoroApplication;
import pomodoro.persistence.PropertiesModeTimeStore;

import javax.swing.Timer;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResetAllControllerTest {
    @TempDir
    Path tempDir;

    @Test
    void cancellationLeavesApplicationAndSwingTimerUnchanged() throws IOException {
        PropertiesModeTimeStore store = seededStore();
        PomodoroApplication application = new PomodoroApplication(store);
        application.toggle(1_000_000_000L);
        Timer swingTimer = new Timer(60_000, event -> { });
        AtomicInteger refreshCount = new AtomicInteger();
        swingTimer.start();

        try {
            new ResetAllController(application, swingTimer, () -> false, refreshCount::incrementAndGet)
                    .execute();

            PomodoroApplication.State state = application.state(1_000_000_000L);
            assertTrue(swingTimer.isRunning());
            assertTrue(state.isRunning());
            assertEquals(60L, state.focusSeconds());
            assertEquals(30L, state.breakSeconds());
            assertEquals(0, refreshCount.get());
        } finally {
            swingTimer.stop();
        }
    }

    @Test
    void confirmationStopsTimerClearsTotalsAndRefreshesUi() throws IOException {
        PropertiesModeTimeStore store = seededStore();
        PomodoroApplication application = new PomodoroApplication(store);
        application.toggle(1_000_000_000L);
        Timer swingTimer = new Timer(60_000, event -> { });
        AtomicInteger refreshCount = new AtomicInteger();
        swingTimer.start();

        new ResetAllController(application, swingTimer, () -> true, refreshCount::incrementAndGet)
                .execute();

        PomodoroApplication.State state = application.state(1_000_000_000L);
        assertFalse(swingTimer.isRunning());
        assertFalse(state.isRunning());
        assertEquals(1500, state.secondsLeft());
        assertEquals(0L, state.focusSeconds());
        assertEquals(0L, state.breakSeconds());
        assertEquals(0L, store.load().focusSeconds());
        assertEquals(0L, store.load().breakSeconds());
        assertEquals(1, refreshCount.get());
    }

    private PropertiesModeTimeStore seededStore() throws IOException {
        PropertiesModeTimeStore store = new PropertiesModeTimeStore(tempDir.resolve("stats.properties"));
        store.save(60L, 30L);
        return store;
    }
}
