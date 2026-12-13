package pomodoro.presentation;

import pomodoro.application.PomodoroApplication;

import javax.swing.Timer;
import java.util.Objects;
import java.util.function.BooleanSupplier;

final class ResetAllController {
    private final PomodoroApplication application;
    private final Timer timer;
    private final BooleanSupplier confirmation;
    private final Runnable afterReset;

    ResetAllController(
            PomodoroApplication application,
            Timer timer,
            BooleanSupplier confirmation,
            Runnable afterReset) {
        this.application = Objects.requireNonNull(application, "application");
        this.timer = Objects.requireNonNull(timer, "timer");
        this.confirmation = Objects.requireNonNull(confirmation, "confirmation");
        this.afterReset = Objects.requireNonNull(afterReset, "afterReset");
    }

    void execute() {
        if (!confirmation.getAsBoolean()) {
            return;
        }
        timer.stop();
        application.resetAll();
        afterReset.run();
    }
}
