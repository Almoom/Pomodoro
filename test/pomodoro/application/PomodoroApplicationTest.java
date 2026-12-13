package pomodoro.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pomodoro.persistence.PropertiesModeTimeStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PomodoroApplicationTest {
    @TempDir
    Path tempDir;

    @Test
    void resetAllPersistsZerosAcrossRestart() throws IOException {
        Path statsFile = tempDir.resolve("stats.properties");
        PropertiesModeTimeStore store = new PropertiesModeTimeStore(statsFile);
        store.save(1234L, 567L);

        PomodoroApplication application = new PomodoroApplication(store);
        application.resetAll();
        PomodoroApplication restarted =
                new PomodoroApplication(new PropertiesModeTimeStore(statsFile));

        PomodoroApplication.State state = restarted.state(0L);
        assertEquals(0L, state.focusSeconds());
        assertEquals(0L, state.breakSeconds());
        assertNull(restarted.persistenceError());
    }

    @Test
    void explicitResetRecoversFromMalformedSavedStats() throws IOException {
        Path statsFile = tempDir.resolve("stats.properties");
        Files.writeString(statsFile, "focusSeconds=\\u00G0\n");
        PomodoroApplication application =
                new PomodoroApplication(new PropertiesModeTimeStore(statsFile));
        assertNotNull(application.persistenceError());

        application.resetAll();
        PomodoroApplication restarted =
                new PomodoroApplication(new PropertiesModeTimeStore(statsFile));

        assertNull(restarted.persistenceError());
        assertEquals(0L, restarted.state(0L).focusSeconds());
        assertEquals(0L, restarted.state(0L).breakSeconds());
    }
}
