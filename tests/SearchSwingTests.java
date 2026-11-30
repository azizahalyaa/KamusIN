import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.lang.reflect.Field;
import java.util.TimerTask;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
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
            display.setText("1 / 0");
            display.postActionEvent();
            check(component(dialog, JLabel.class, null).getText().contains("membagi dengan nol"),
                    "Calculator displays the divide-by-zero error");
        } finally {
            dialog.dispose();
        }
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
