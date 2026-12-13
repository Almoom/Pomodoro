package pomodoro.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class PropertiesModeTimeStore {
    private final Path file;

    public PropertiesModeTimeStore() {
        this(Paths.get(System.getProperty("user.home"), ".pomodoro-stats.properties"));
    }

    public PropertiesModeTimeStore(Path file) {
        this.file = file;
    }

    public Totals load() throws IOException {
        Properties properties = new Properties();
        if (Files.exists(file)) {
            try (InputStream input = Files.newInputStream(file)) {
                properties.load(input);
            }
        }
        return new Totals(
                parseSeconds(properties.getProperty("focusSeconds")),
                parseSeconds(properties.getProperty("breakSeconds")));
    }

    public void save(long focusSeconds, long breakSeconds) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("focusSeconds", Long.toString(Math.max(0L, focusSeconds)));
        properties.setProperty("breakSeconds", Long.toString(Math.max(0L, breakSeconds)));

        Path temporaryFile = Files.createTempFile(file.getParent(), ".pomodoro-stats-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporaryFile)) {
                properties.store(output, "Pomodoro mode totals");
            }
            try {
                Files.move(temporaryFile, file,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static long parseSeconds(String value) {
        if (value == null) {
            return 0L;
        }
        try {
            return Math.max(0L, Long.parseLong(value));
        } catch (NumberFormatException exception) {
            return 0L;
        }
    }

    public static final class Totals {
        private final long focusSeconds;
        private final long breakSeconds;

        public Totals(long focusSeconds, long breakSeconds) {
            this.focusSeconds = Math.max(0L, focusSeconds);
            this.breakSeconds = Math.max(0L, breakSeconds);
        }

        public long focusSeconds() {
            return focusSeconds;
        }

        public long breakSeconds() {
            return breakSeconds;
        }
    }
}
