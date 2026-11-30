package easteregg;

import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;
import javax.swing.*;

final class MiniTools {
    private static final Locale INDONESIAN = Locale.forLanguageTag("id-ID");
    private MiniTools() {
    }

    static JButton button(String title, Runnable action) {
        JButton button = new JButton(title);
        button.addActionListener(event -> action.run());
        return button;
    }

    static JPanel form(String label, String action, Function<String, String> transform) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JTextField input = new JTextField(26);
        JLabel inputLabel = new JLabel(label);
        inputLabel.setLabelFor(input);
        JPanel entry = new JPanel(new BorderLayout(6, 6));
        entry.add(inputLabel, BorderLayout.NORTH);
        entry.add(input, BorderLayout.CENTER);
        panel.add(entry, BorderLayout.NORTH);
        JTextArea output = new JTextArea(4, 26);
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.getAccessibleContext().setAccessibleName("Hasil");
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        JButton submit = button(action, () -> {
            try {
                output.setText(transform.apply(input.getText()));
            } catch (IllegalArgumentException ex) {
                output.setText(ex.getMessage());
            }
            output.setCaretPosition(0);
        });
        input.addActionListener(event -> submit.doClick(0));
        panel.add(submit, BorderLayout.SOUTH);
        return panel;
    }

    static JPanel stopwatch() {
        return new StopwatchPanel();
    }

    static JPanel calendar() {
        return new CalendarPanel();
    }

    static JPanel typing() {
        return new TypingPanel();
    }

    private static final class StopwatchPanel extends JPanel {
        private final JLabel display = new JLabel("00:00.0", SwingConstants.CENTER);
        private long started;
        private long elapsed;
        private final Timer timer = new Timer(100, event -> refresh());

        private StopwatchPanel() {
            super(new BorderLayout(8, 8));
            display.setFont(display.getFont().deriveFont(32f));
            display.setPreferredSize(new Dimension(250, 65));
            add(display, BorderLayout.CENTER);
            JPanel buttons = new JPanel(new GridLayout(1, 3, 6, 6));
            buttons.add(button("Mulai", () -> {
                if (!timer.isRunning()) {
                    started = System.nanoTime();
                    timer.start();
                }
            }));
            buttons.add(button("Jeda", this::pause));
            buttons.add(button("Reset", () -> {
                timer.stop();
                elapsed = 0;
                refresh();
            }));
            add(buttons, BorderLayout.SOUTH);
        }

        private void pause() {
            if (timer.isRunning()) {
                elapsed += System.nanoTime() - started;
                timer.stop();
                refresh();
            }
        }

        private void refresh() {
            long nanos = elapsed + (timer.isRunning() ? System.nanoTime() - started : 0);
            long tenths = nanos / 100_000_000L;
            display.setText(String.format(Locale.ROOT, "%02d:%02d.%d", tenths / 600, tenths / 10 % 60, tenths % 10));
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }
    }

    private static final class CalendarPanel extends JPanel {
        private final JLabel title = new JLabel("", SwingConstants.CENTER);
        private final JPanel days = new JPanel(new GridLayout(7, 7, 4, 4));
        private final LocalDate today = LocalDate.now();
        private YearMonth month = YearMonth.from(today);

        private CalendarPanel() {
            super(new BorderLayout(8, 8));
            JPanel navigation = new JPanel(new BorderLayout());
            navigation.add(button("‹", () -> changeMonth(-1)), BorderLayout.WEST);
            navigation.add(title, BorderLayout.CENTER);
            navigation.add(button("›", () -> changeMonth(1)), BorderLayout.EAST);
            add(navigation, BorderLayout.NORTH);
            days.setPreferredSize(new Dimension(310, 210));
            add(days, BorderLayout.CENTER);
            add(button("Hari ini", () -> {
                month = YearMonth.from(today);
                refresh();
            }), BorderLayout.SOUTH);
            refresh();
        }

        private void changeMonth(int step) {
            month = month.plusMonths(step);
            refresh();
        }

        private void refresh() {
            title.setText(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", INDONESIAN)));
            days.removeAll();
            for (String day : new String[]{"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"}) {
                days.add(new JLabel(day, SwingConstants.CENTER));
            }
            int first = month.atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < 42; i++) {
                int day = i - first + 1;
                JLabel cell = new JLabel(day > 0 && day <= month.lengthOfMonth() ? Integer.toString(day) : "",
                        SwingConstants.CENTER);
                if (month.equals(YearMonth.from(today)) && day == today.getDayOfMonth()) {
                    cell.setOpaque(true);
                    cell.setBackground(new Color(218, 232, 248));
                    cell.setForeground(Color.BLACK);
                }
                days.add(cell);
            }
            days.revalidate();
            days.repaint();
        }
    }

    private static final class TypingPanel extends JPanel {
        private static final String TARGET = "KamusIN membantu belajar kosakata bahasa Inggris.";
        private final JTextField input = new JTextField(34);
        private final JLabel result = new JLabel("Tekan Mulai untuk menjalankan timer.");
        private final JButton finish;
        private long start;

        private TypingPanel() {
            super(new BorderLayout(8, 8));
            JLabel prompt = new JLabel(TARGET);
            prompt.setLabelFor(input);
            add(prompt, BorderLayout.NORTH);
            input.setEnabled(false);
            input.addActionListener(event -> finish());
            add(input, BorderLayout.CENTER);
            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
            finish = button("Selesai", this::finish);
            finish.setEnabled(false);
            controls.add(button("Mulai", () -> {
                input.setText("");
                input.setEnabled(true);
                finish.setEnabled(true);
                start = System.nanoTime();
                result.setText("Waktu sedang berjalan.");
                input.requestFocusInWindow();
            }));
            controls.add(finish);
            JPanel bottom = new JPanel(new BorderLayout(6, 6));
            bottom.add(controls, BorderLayout.NORTH);
            bottom.add(result, BorderLayout.SOUTH);
            add(bottom, BorderLayout.SOUTH);
        }

        private void finish() {
            if (!input.isEnabled()) {
                return;
            }
            double seconds = Math.max(0.1, (System.nanoTime() - start) / 1_000_000_000.0);
            String text = input.getText();
            int correct = 0;
            for (int i = 0; i < Math.min(text.length(), TARGET.length()); i++) {
                if (text.charAt(i) == TARGET.charAt(i)) {
                    correct++;
                }
            }
            result.setText(String.format(INDONESIAN, "%.1f detik | %.0f kata/menit | %d/%d karakter benar",
                    seconds, (correct / 5.0) * 60 / seconds, correct, TARGET.length()));
            input.setEnabled(false);
            finish.setEnabled(false);
        }
    }
}
