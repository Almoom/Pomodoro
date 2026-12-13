package pomodoro.presentation;

import pomodoro.application.PomodoroApplication;
import pomodoro.domain.PomodoroMode;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.geom.Arc2D;

public class Main {
    private static final Color BACKGROUND = new Color(18, 23, 34);
    private static final Color PANEL = new Color(27, 34, 48);
    private static final Color MUTED = new Color(151, 163, 183);
    private static final Color ACCENT = new Color(255, 111, 97);

    private JFrame frame;
    private JLabel modeLabel;
    private JLabel timeLabel;
    private JLabel statusLabel;
    private JLabel totalsLabel;
    private JButton startButton;
    private JButton focusButton;
    private JButton breakButton;
    private String statusMessage;
    private final PomodoroApplication application = new PomodoroApplication();
    private Timer timer;
    private ResetAllController resetAllController;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().show());
    }

    private void show() {
        frame = new JFrame("Pomodoro");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(440, 650);
        frame.setMinimumSize(new Dimension(380, 580));
        frame.setLocationRelativeTo(null);
        frame.setContentPane(buildUi());
        timer = new Timer(1000, event -> tick());
        resetAllController = new ResetAllController(
                application, timer, this::confirmResetAll, this::refreshAfterResetAll);
        frame.setVisible(true);
    }

    private JPanel buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(BACKGROUND);
        root.setBorder(new EmptyBorder(28, 34, 28, 34));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel brand = new JLabel("◷  POMODORO");
        brand.setFont(new Font("SansSerif", Font.BOLD, 15));
        brand.setForeground(Color.WHITE);
        JLabel today = new JLabel("FOCUS TIMER");
        today.setFont(new Font("SansSerif", Font.BOLD, 10));
        today.setForeground(MUTED);
        header.add(brand, BorderLayout.WEST);
        header.add(today, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel modes = new JPanel(new GridLayout(1, 2, 6, 0));
        modes.setBackground(PANEL);
        modes.setBorder(new EmptyBorder(5, 5, 5, 5));
        focusButton = modeButton("Фокус", true);
        breakButton = modeButton("Перерыв", false);
        focusButton.addActionListener(e -> setMode(true));
        breakButton.addActionListener(e -> setMode(false));
        modes.add(focusButton);
        modes.add(breakButton);
        modes.setMaximumSize(new Dimension(300, 46));
        modes.setAlignmentX(Component.CENTER_ALIGNMENT);

        modeLabel = new JLabel("Время сосредоточиться");
        modeLabel.setForeground(MUTED);
        modeLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timeLabel = new JLabel();
        timeLabel.setForeground(Color.WHITE);
        timeLabel.setFont(new Font("SansSerif", Font.BOLD, 62));
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel();
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        setStatus("25 минут работы · 5 минут отдыха");

        totalsLabel = new JLabel();
        totalsLabel.setForeground(MUTED);
        totalsLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        totalsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateTime();

        JPanel clock = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight()) - 20;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                g.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(47, 56, 73));
                g.drawOval(x + 5, y + 5, size - 10, size - 10);
                PomodoroApplication.State state = application.state(System.nanoTime());
                g.setColor(state.mode() == PomodoroMode.FOCUS ? ACCENT : new Color(92, 196, 157));
                double progress = state.totalSeconds() == 0
                        ? 0
                        : (double) state.secondsLeft() / state.totalSeconds();
                g.draw(new Arc2D.Double(x + 5, y + 5, size - 10, size - 10, 90, -360 * progress, Arc2D.OPEN));
                g.dispose();
            }
        };
        clock.setOpaque(false);
        clock.setPreferredSize(new Dimension(290, 290));
        clock.setMaximumSize(new Dimension(310, 310));
        clock.setAlignmentX(Component.CENTER_ALIGNMENT);
        clock.add(timeLabel);

        startButton = new JButton("Начать фокус");
        stylePrimary(startButton);
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> toggleTimer());

        JButton reset = new JButton("Сбросить");
        reset.setForeground(MUTED);
        reset.setFont(new Font("SansSerif", Font.BOLD, 13));
        reset.setContentAreaFilled(false);
        reset.setBorderPainted(false);
        reset.setFocusPainted(false);
        reset.addActionListener(e -> resetTimer());

        JButton resetAll = new JButton("Сбросить всё");
        resetAll.setForeground(MUTED);
        resetAll.setFont(new Font("SansSerif", Font.BOLD, 13));
        resetAll.setContentAreaFilled(false);
        resetAll.setBorderPainted(false);
        resetAll.setFocusPainted(false);
        resetAll.addActionListener(e -> resetAllController.execute());

        JPanel resetActions = new JPanel(new GridLayout(1, 2, 4, 0));
        resetActions.setOpaque(false);
        resetActions.add(reset);
        resetActions.add(resetAll);
        resetActions.setMaximumSize(new Dimension(300, 32));
        resetActions.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(Box.createVerticalStrut(18));
        center.add(modes);
        center.add(Box.createVerticalStrut(32));
        center.add(modeLabel);
        center.add(Box.createVerticalStrut(2));
        center.add(clock);
        center.add(Box.createVerticalStrut(2));
        center.add(statusLabel);
        center.add(Box.createVerticalStrut(6));
        center.add(totalsLabel);
        center.add(Box.createVerticalStrut(18));
        startButton.setMaximumSize(new Dimension(300, 52));
        startButton.setPreferredSize(new Dimension(300, 52));
        center.add(startButton);
        center.add(Box.createVerticalStrut(6));
        center.add(resetActions);
        root.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel hint = new JLabel("Один шаг за раз. Ты справишься.");
        hint.setForeground(new Color(112, 125, 147));
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(hint, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private JButton modeButton(String text, boolean selected) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(selected ? Color.WHITE : MUTED);
        button.setBackground(selected ? new Color(51, 61, 79) : PANEL);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        return button;
    }

    private void stylePrimary(JButton button) {
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void setMode(boolean focus) {
        if (application.state(System.nanoTime()).isRunning()) return;
        application.selectMode(focus ? PomodoroMode.FOCUS : PomodoroMode.BREAK);
        updateMode(focus);
        setStatus(focus ? "25 минут работы · 5 минут отдыха" : "Отложи дела и передохни");
        updateTime();
        frame.repaint();
    }

    private void updateMode(boolean focus) {
        focusButton.setForeground(focus ? Color.WHITE : MUTED);
        focusButton.setBackground(focus ? new Color(51, 61, 79) : PANEL);
        breakButton.setForeground(focus ? MUTED : Color.WHITE);
        breakButton.setBackground(focus ? PANEL : new Color(51, 61, 79));
        modeLabel.setText(focus ? "Время сосредоточиться" : "Время немного отдохнуть");
        startButton.setText(focus ? "Начать фокус" : "Начать перерыв");
        startButton.setBackground(focus ? ACCENT : new Color(69, 168, 132));
    }

    private void toggleTimer() {
        long nowNanos = System.nanoTime();
        PomodoroMode finishedMode = application.tick(nowNanos);
        if (finishedMode != null) {
            updateTime();
            showCompletion(finishedMode);
            return;
        }
        boolean wasRunning = application.state(nowNanos).isRunning();
        application.toggle(nowNanos);
        if (wasRunning) {
            updateTime();
            startButton.setText("Продолжить");
            setStatus("На паузе");
        } else {
            timer.start();
            startButton.setText("Пауза");
            setStatus(application.state(System.nanoTime()).mode() == PomodoroMode.FOCUS
                    ? "Сосредоточься на одном деле"
                    : "Отдохни перед следующим шагом");
        }
        refreshPersistenceStatus();
        frame.repaint();
    }

    private void tick() {
        PomodoroMode finishedMode = application.tick(System.nanoTime());
        updateTime();
        if (finishedMode != null) {
            showCompletion(finishedMode);
        }
        refreshPersistenceStatus();
        frame.repaint();
    }

    private void showCompletion(PomodoroMode finishedMode) {
        timer.stop();
        PomodoroMode nextMode = application.state(System.nanoTime()).mode();
        updateMode(nextMode == PomodoroMode.FOCUS);
        setStatus(finishedMode == PomodoroMode.FOCUS
                ? "Фокус окончен — пора отдохнуть."
                : "Перерыв окончен — готов продолжить?");
        Toolkit.getDefaultToolkit().beep();
        frame.repaint();
    }

    private void resetTimer() {
        timer.stop();
        application.reset(System.nanoTime());
        boolean focus = application.state(System.nanoTime()).mode() == PomodoroMode.FOCUS;
        updateMode(focus);
        setStatus(focus ? "25 минут работы · 5 минут отдыха" : "Отложи дела и передохни");
        updateTime();
        frame.repaint();
    }

    private boolean confirmResetAll() {
        Object[] options = {"Отмена", "Сбросить"};
        int choice = JOptionPane.showOptionDialog(
                frame,
                "Обнулить итоги фокуса и отдыха и сбросить текущий таймер?",
                "Общий сброс",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]);
        return choice == 1;
    }

    private void refreshAfterResetAll() {
        boolean focus = application.state(System.nanoTime()).mode() == PomodoroMode.FOCUS;
        updateMode(focus);
        setStatus(focus ? "25 минут работы · 5 минут отдыха" : "Отложи дела и передохни");
        updateTime();
        frame.repaint();
    }

    private void setStatus(String message) {
        statusMessage = message;
        refreshPersistenceStatus();
    }

    private void refreshPersistenceStatus() {
        String error = application.persistenceError();
        statusLabel.setText(error != null ? error : statusMessage);
    }

    private void updateTime() {
        PomodoroApplication.State state = application.state(System.nanoTime());
        int secondsLeft = state.secondsLeft();
        timeLabel.setText(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60));
        if (totalsLabel != null) {
            totalsLabel.setText(String.format(
                    "<html>Фокус всего: %s<br>Перерыв всего: %s</html>",
                    formatDuration(state.focusSeconds()),
                    formatDuration(state.breakSeconds())));
        }
    }

    private String formatDuration(long seconds) {
        long hours = seconds / 3600;
        long minutes = seconds / 60 % 60;
        long remainingSeconds = seconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, remainingSeconds);
    }
}
