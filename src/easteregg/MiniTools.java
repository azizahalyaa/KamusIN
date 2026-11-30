package easteregg;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;
import javax.swing.*;

final class MiniTools {
    private static final Locale INDONESIAN = Locale.forLanguageTag("id-ID");
    private static final String MORSE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String[] MORSE = {
            ".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..", ".---", "-.-", ".-..", "--", "-.",
            "---", ".--.", "--.-", ".-.", "...", "-", "..-", "...-", ".--", "-..-", "-.--", "--..", "-----",
            ".----", "..---", "...--", "....-", ".....", "-....", "--...", "---..", "----."
    };
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";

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

    static String toMorse(String text) {
        StringBuilder output = new StringBuilder();
        for (char letter : text.trim().toUpperCase(Locale.ROOT).toCharArray()) {
            if (output.length() > 0) {
                output.append(' ');
            }
            int index = MORSE_ALPHABET.indexOf(letter);
            output.append(index >= 0 ? MORSE[index] : Character.isWhitespace(letter) ? "/" : "?");
        }
        return output.toString();
    }

    static String toBinary(String text) {
        StringBuilder output = new StringBuilder();
        for (byte value : text.getBytes(StandardCharsets.UTF_8)) {
            if (output.length() > 0) {
                output.append(' ');
            }
            String bits = Integer.toBinaryString(value & 0xff);
            output.append("00000000", 0, 8 - bits.length()).append(bits);
        }
        return output.toString();
    }

    static JPanel stopwatch() {
        return new StopwatchPanel();
    }

    static JPanel calendar() {
        return new CalendarPanel();
    }

    static JPanel draw() {
        return new DrawingPanel();
    }

    static JPanel color() {
        JColorChooser chooser = new JColorChooser(Color.BLUE);
        JLabel value = new JLabel();
        Runnable refresh = () -> {
            Color color = chooser.getColor();
            value.setText(String.format("RGB %d, %d, %d  |  #%02X%02X%02X", color.getRed(), color.getGreen(),
                    color.getBlue(), color.getRed(), color.getGreen(), color.getBlue()));
        };
        chooser.getSelectionModel().addChangeListener(event -> refresh.run());
        refresh.run();
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(chooser, BorderLayout.CENTER);
        panel.add(value, BorderLayout.SOUTH);
        return panel;
    }

    static JPanel password() {
        SecureRandom random = new SecureRandom();
        JTextField output = new JTextField(24);
        output.setEditable(false);
        output.getAccessibleContext().setAccessibleName("Kata sandi");
        JSpinner length = new JSpinner(new SpinnerNumberModel(16, 8, 64, 1));
        JLabel label = new JLabel("Panjang");
        label.setLabelFor(length);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        actions.add(label);
        actions.add(length);
        actions.add(button("Buat kata sandi", () -> {
            StringBuilder password = new StringBuilder();
            for (int i = 0; i < (Integer) length.getValue(); i++) {
                password.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
            }
            output.setText(password.toString());
            output.requestFocusInWindow();
            output.selectAll();
        }));
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(actions, BorderLayout.NORTH);
        panel.add(output, BorderLayout.CENTER);
        return panel;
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

    private static final class DrawingPanel extends JPanel {
        private final BufferedImage surface = new BufferedImage(430, 270, BufferedImage.TYPE_INT_RGB);
        private final JPanel canvas;
        private Color ink = Color.BLACK;

        private DrawingPanel() {
            super(new BorderLayout(6, 6));
            canvas = new JPanel() {
                @Override
                protected void paintComponent(Graphics graphics) {
                    super.paintComponent(graphics);
                    graphics.drawImage(surface, 0, 0, null);
                }
            };
            canvas.setPreferredSize(new Dimension(surface.getWidth(), surface.getHeight()));
            MouseAdapter brush = new MouseAdapter() {
                private Point last;

                @Override
                public void mousePressed(MouseEvent event) {
                    if (SwingUtilities.isLeftMouseButton(event)) {
                        last = event.getPoint();
                        paintTo(last);
                    }
                }

                @Override
                public void mouseDragged(MouseEvent event) {
                    if (last != null) {
                        paintTo(event.getPoint());
                    }
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    last = null;
                }

                private void paintTo(Point point) {
                    Graphics2D graphics = surface.createGraphics();
                    graphics.setColor(ink);
                    graphics.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    graphics.drawLine(last.x, last.y, point.x, point.y);
                    graphics.dispose();
                    last = point;
                    canvas.repaint();
                }
            };
            canvas.addMouseListener(brush);
            canvas.addMouseMotionListener(brush);
            add(canvas, BorderLayout.CENTER);
            JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
            tools.add(button("Hitam", () -> ink = Color.BLACK));
            tools.add(button("Biru", () -> ink = new Color(32, 99, 175)));
            tools.add(button("Merah", () -> ink = new Color(178, 54, 58)));
            tools.add(button("Hapus gambar", this::clear));
            add(tools, BorderLayout.SOUTH);
            clear();
        }

        private void clear() {
            Graphics2D graphics = surface.createGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, surface.getWidth(), surface.getHeight());
            graphics.dispose();
            canvas.repaint();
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
