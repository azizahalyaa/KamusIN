import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.SecondaryLoop;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.TimerTask;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import ui.MainWindow;

public class SearchSwingTests {
    public static void main(String[] args) throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("Swing tests need a desktop session. Use tests/run.cmd --unit for unit tests.");
        }
        java.util.Timer watchdog = new java.util.Timer(true);
        watchdog.schedule(new TimerTask() {
            @Override
            public void run() {
                System.err.println("FAIL: Swing tests timed out. Check for a stuck dialog.");
                System.exit(1);
            }
        }, 30000);
        try {
            SearchSwingTests tests = new SearchSwingTests();
            SwingUtilities.invokeAndWait(tests::openWindow);
            try {
                tests.waitForDataset();
                SwingUtilities.invokeAndWait(tests::runSearches);
            } finally {
                SwingUtilities.invokeAndWait(tests.window::dispose);
            }
        } finally {
            watchdog.cancel();
        }
    }

    private MainWindow window;
    private JTextField input;
    private JTextArea result;
    private JLabel status;
    private JButton find;

    private void openWindow() {
        window = new MainWindow();
        input = component(window, JTextField.class, null);
        result = component(window, JTextArea.class, null);
        find = component(window, JButton.class, "Cari");
        try {
            Field field = MainWindow.class.getDeclaredField("status");
            field.setAccessible(true);
            status = (JLabel) field.get(window);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError("Cannot read the dataset status", ex);
        }
        window.setVisible(true);
        try {
            input.setText("kalkulator");
            input.postActionEvent();
            find.doClick(0);
            check(!result.getText().contains("belum ditemukan"), "Search does not report a miss during load");
            input.setText("");
        } catch (AssertionError ex) {
            window.dispose();
            throw ex;
        }
    }

    private void waitForDataset() throws Exception {
        String[] label = {""};
        long deadline = System.nanoTime() + 15_000_000_000L;
        while (System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> label[0] = status.getText());
            if (label[0].startsWith("Dataset siap:")) return;
            if (label[0].startsWith("Dataset belum termuat:")) break;
            Thread.sleep(25);
        }
        throw new AssertionError("Test dataset did not load: " + label[0]);
    }

    private void runSearches() {
        input.setText("ma");
        check(status.getText().startsWith("Saran:"), "Prefix displays suggestions");
        input.setText("m");
        check(status.getText().startsWith("Dataset siap:"), "Short input clears old suggestions");
        input.setText("ma");
        input.setText("");
        check(status.getText().startsWith("Dataset siap:"), "Empty input clears old suggestions");
        input.setText("ma");
        input.setText("zzzzzqqq");
        check(status.getText().startsWith("Dataset siap:"), "Unmatched input clears old suggestions");
        find.doClick(0);
        check(result.getText().contains("belum ditemukan") && !result.getText().contains("Saran kata:"),
                "Missing word has no empty suggestion heading");

        input.setText("rumah");
        input.postActionEvent();
        check(result.getText().startsWith("Kata: rumah") && activeDialog() == null,
                "Ordinary search only displays the definition");

        input.setText("  KALKULATOR  ");
        check(activeDialog() == null, "Typing alone does not open the calculator");
        checkCalculator(input::postActionEvent, "Enter displays the definition and opens the calculator");
        checkCalculator(() -> find.doClick(0), "Cari displays the definition and opens the calculator");
        checkKeywordWindows();
        checkAwas();
        checkMiniAppControls();
    }

    private void checkAwas() {
        File assets = new File("resources/easteregg");
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new File(assets, "awas.wav"))) {
            check(stream.getFrameLength() > 0, "Awas includes playable WAV data");
            check(ImageIO.read(new File(assets, "sule.jpg")) != null, "Awas includes a readable photo");
        } catch (Exception ex) {
            throw new AssertionError("Missing or unreadable Awas media", ex);
        }
        for (String keyword : new String[]{"Awas", "awas"}) {
            JDialog dialog = openApp(keyword, "Awas, ada Sule!");
            try {
                check(result.getText().startsWith("Kata: awas"), "Awas preserves the dictionary definition");
                JPanel artwork = namedComponent(dialog, JPanel.class, "Gambar Awas Ada Sule");
                int start = artworkPixel(artwork);
                waitOnEdt(650);
                int finish = artworkPixel(artwork);
                check(start != finish, "The photo fades in");
                component(dialog, JButton.class, "Putar ulang").doClick(0);
                check(artworkPixel(artwork) == start, "Replay starts the photo animation again");
            } finally {
                dialog.dispose();
            }
        }
    }

    private static int artworkPixel(JPanel artwork) {
        BufferedImage capture = new BufferedImage(artwork.getWidth(), artwork.getHeight(), BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics graphics = capture.getGraphics();
        try {
            artwork.paint(graphics);
        } finally {
            graphics.dispose();
        }
        return capture.getRGB(capture.getWidth() / 2, capture.getHeight() / 2);
    }

    private void checkCalculator(Runnable submit, String name) {
        submit.run();
        JDialog dialog = activeDialog();
        check(dialog != null && "Kalkulator".equals(dialog.getTitle())
                && result.getText().startsWith("Kata: kalkulator"), name);
        try {
            for (String button : new String[]{"1", "2", "×", "4", "="}) {
                component(dialog, JButton.class, button).doClick(0);
            }
            JTextField display = component(dialog, JTextField.class, null);
            check("48".equals(display.getText()), "Calculator keypad evaluates 12 × 4");
            JLabel feedback = component(dialog, JLabel.class, null);
            check(feedback.getText().trim().isEmpty(), "Calculator shows its result only in the display");
            display.setText("1 / 0");
            display.postActionEvent();
            check(feedback.getText().contains("membagi dengan nol"),
                    "Calculator displays the divide-by-zero error");
            display.setText("1 + 1");
            check(feedback.getText().trim().isEmpty(), "Editing clears the previous error");
        } finally {
            dialog.dispose();
        }
    }

    private void checkKeywordWindows() {
        check(component(window, JButton.class, "14 Mini Apps ✦") == null, "Dictionary has no mini-app menu");
        String[][] apps = {
                {"pengukur waktu", "Pengukur waktu"},
                {"konversi satuan", "Konversi satuan"},
                {"kalender", "Kalender"},
                {"ular", "Permainan ular"},
                {"tiga segaris", "Tiga segaris"},
                {"ingat pasangan", "Ingat pasangan"},
                {"suit", "Suit"},
                {"batu gunting kertas", "Suit"},
                {"papan gambar", "Papan gambar"},
                {"pemilih warna", "Pemilih warna"},
                {"sandi morse", "Sandi Morse"},
                {"konversi biner", "Konversi biner"},
                {"pembuat kata sandi", "Pembuat kata sandi"},
                {"uji mengetik", "Uji mengetik"}
        };
        for (String[] app : apps) {
            JDialog dialog = openApp(app[0], app[1]);
            try {
                check(!result.getText().contains("belum ditemukan"), "Recognized shortcut " + app[0]);
            } finally {
                dialog.dispose();
            }
        }
        JDialog dialog = openApp("  SANDI   MORSE  ", "Sandi Morse");
        try {
            input.postActionEvent();
            int visible = 0;
            for (Window child : window.getOwnedWindows()) {
                if (child.isShowing()) visible++;
            }
            check(visible == 1, "Repeated search reuses the open app");
        } finally {
            dialog.dispose();
        }
    }

    private JDialog openApp(String keyword, String title) {
        input.setText(keyword);
        input.postActionEvent();
        JDialog dialog = activeDialog();
        check(dialog != null && title.equals(dialog.getTitle()) && dialog.getOwner() == window,
                keyword + " opens " + title);
        return dialog;
    }

    private void checkMiniAppControls() {
        checkForm("konversi satuan", "Konversi satuan", "Konversi", "NaN", "Masukkan angka yang valid.");
        checkForm("konversi satuan", "Konversi satuan", "Konversi", "1500", "1500.0 m = 150000.0 cm = 1.5 km");
        checkForm("sandi morse", "Sandi Morse", "Ubah ke Morse", "SOS", "... --- ...");
        checkForm("konversi biner", "Konversi biner", "Ubah ke biner", "é", "11000011 10101001");

        JDialog board = openApp("tiga segaris", "Tiga segaris");
        try {
            for (int cell : new int[]{1, 4, 2, 5, 3}) {
                JButton button = namedComponent(board, JButton.class, "Kotak " + cell);
                button.doClick(0);
                check(!button.isEnabled(), "Played cell " + cell + " is locked");
            }
            check("X menang!".equals(component(board, JLabel.class, null).getText()), "Tic-tac-toe detects a win");
            component(board, JButton.class, "Main lagi").doClick(0);
            for (int cell : new int[]{1, 2, 3, 5, 4, 6, 8, 7, 9}) {
                namedComponent(board, JButton.class, "Kotak " + cell).doClick(0);
            }
            check("Seri!".equals(component(board, JLabel.class, null).getText()), "Tic-tac-toe detects a draw");
        } finally {
            board.dispose();
        }

        JDialog memory = openApp("ingat pasangan", "Ingat pasangan");
        try {
            JButton card = namedComponent(memory, JButton.class, "Kartu 1");
            check("?".equals(card.getText()), "Memory cards start face down");
            card.doClick(0);
            check(!"?".equals(card.getText()) && !card.isEnabled(), "A flipped card cannot be selected twice");
            component(memory, JButton.class, "Acak ulang").doClick(0);
            check("?".equals(card.getText()) && card.isEnabled(), "Memory reset hides cards again");
        } finally {
            memory.dispose();
        }

        JDialog snake = openApp("ular", "Permainan ular");
        try {
            component(snake, JButton.class, "Mulai / Ulang").doClick(0);
            JLabel status = component(snake, JLabel.class, null);
            check(status.getText().startsWith("Skor:"), "Snake starts with a score");
            waitOnEdt(3000);
            check(status.getText().startsWith("Permainan selesai."), "Snake stops after hitting the wall");
        } finally {
            snake.dispose();
        }

        JDialog password = openApp("pembuat kata sandi", "Pembuat kata sandi");
        try {
            component(password, JButton.class, "Buat kata sandi").doClick(0);
            check(namedComponent(password, JTextField.class, "Kata sandi").getText().length() == 16,
                    "Password generator produces a 16-character value by default");
        } finally {
            password.dispose();
        }

        JDialog stopwatch = openApp("pengukur waktu", "Pengukur waktu");
        try {
            component(stopwatch, JButton.class, "Mulai").doClick(0);
            waitOnEdt(350);
            component(stopwatch, JButton.class, "Jeda").doClick(0);
            JLabel time = component(stopwatch, JLabel.class, null);
            check(!"00:00.0".equals(time.getText()), "Stopwatch measures elapsed time");
            component(stopwatch, JButton.class, "Reset").doClick(0);
            check("00:00.0".equals(time.getText()), "Stopwatch resets to zero");
        } finally {
            stopwatch.dispose();
        }
        checkSuit();
    }

    private void checkSuit() {
        JDialog dialog = openApp("suit", "Suit");
        try {
            String[] choices = {"Batu", "Gunting", "Kertas"};
            JLabel resultLabel = component(dialog, JLabel.class, null);
            for (int i = 0; i < choices.length; i++) {
                Set<String> opponents = new HashSet<>();
                for (int attempt = 0; attempt < 50 && opponents.size() < choices.length; attempt++) {
                    component(dialog, JButton.class, choices[i]).doClick(0);
                    String[] parts = resultLabel.getText().split("\\. ", 2);
                    String opponent = parts[0].substring("Komputer: ".length());
                    opponents.add(opponent);
                    String expected = choices[i].equals(opponent) ? "Seri."
                            : choices[(i + 1) % choices.length].equals(opponent) ? "Kamu menang!" : "Komputer menang!";
                    if (!expected.equals(parts[1])) {
                        throw new AssertionError(choices[i] + " against " + opponent + ": " + parts[1]);
                    }
                }
                check(opponents.size() == choices.length, choices[i] + " has correct win, loss, and tie outcomes");
            }
        } finally {
            dialog.dispose();
        }
    }

    private static void waitOnEdt(int milliseconds) {
        SecondaryLoop loop = Toolkit.getDefaultToolkit().getSystemEventQueue().createSecondaryLoop();
        Timer timer = new Timer(milliseconds, event -> loop.exit());
        timer.setRepeats(false);
        timer.start();
        try {
            loop.enter();
        } finally {
            timer.stop();
        }
    }

    private void checkForm(String keyword, String title, String button, String value, String expected) {
        JDialog dialog = openApp(keyword, title);
        try {
            component(dialog, JTextField.class, null).setText(value);
            component(dialog, JButton.class, button).doClick(0);
            check(expected.equals(component(dialog, JTextArea.class, null).getText()), title + " processes " + value);
        } finally {
            dialog.dispose();
        }
    }

    private static <T extends Component> T namedComponent(Component root, Class<T> type, String name) {
        if (type.isInstance(root) && name.equals(root.getAccessibleContext().getAccessibleName())) {
            return type.cast(root);
        }
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                T found = namedComponent(child, type, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JDialog activeDialog() {
        for (Window window : Window.getWindows()) {
            if (window instanceof JDialog && window.isShowing()) {
                return (JDialog) window;
            }
        }
        return null;
    }

    private static <T extends Component> T component(Component root, Class<T> type, String label) {
        if (type.isInstance(root) && (label == null || root instanceof JButton && label.equals(((JButton) root).getText()))) {
            return type.cast(root);
        }
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                T found = component(child, type, label);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }
}
