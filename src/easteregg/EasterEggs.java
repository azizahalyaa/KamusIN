package easteregg;

import java.awt.Component;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import service.DictionaryService;

public final class EasterEggs {
    private static final Map<String, MiniApp> KEYWORDS = new HashMap<>();

    static {
        register("awas", "Awas, ada Sule!", AwasPanel::new);
        KEYWORDS.put("mobil", new MiniApp("", EasterEggs::carPhoto, true));
        register("kalkulator", "Kalkulator", CalculatorPanel::new);
        register("pengukur waktu", "Pengukur waktu", MiniTools::stopwatch);
        register("konversi satuan", "Konversi satuan",
                () -> MiniTools.form("Jarak dalam meter", "Konversi", EasterEggs::convertMeters));
        register("kalender", "Kalender", MiniTools::calendar);
        register("ular", "Permainan ular", MiniGames::snake);
        register("tiga segaris", "Tiga segaris", MiniGames::ticTacToe);
        register("uji mengetik", "Uji mengetik", MiniTools::typing);
    }

    private EasterEggs() {
    }

    private static void register(String word, String title, Supplier<? extends JComponent> content) {
        KEYWORDS.put(word, new MiniApp(title, content, false));
    }

    public static boolean hasKeyword(String word) {
        return KEYWORDS.containsKey(DictionaryService.normalize(word));
    }

    public static void openForWord(Component parent, String word) {
        MiniApp app = KEYWORDS.get(DictionaryService.normalize(word));
        if (app == null) {
            return;
        }
        try {
            MiniAppWindow.show(parent, app.title, app.content, app.transparent);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(parent, "Mini-app tidak dapat dibuka: " + ex.getMessage());
        }
    }

    private static JLabel carPhoto() {
        ImageIcon photo = new ImageIcon("resources/easteregg/chery-j6.png");
        if (photo.getIconWidth() <= 0) {
            throw new IllegalStateException("Gambar Chery J6 tidak dapat dimuat.");
        }
        if (photo.getIconWidth() > 640) {
            photo = new ImageIcon(photo.getImage().getScaledInstance(640, -1, Image.SCALE_SMOOTH));
        }
        JLabel picture = new JLabel(photo);
        picture.getAccessibleContext().setAccessibleName("Chery J6");
        return picture;
    }

    private static final String NUM = "[+-]?(?:\\d+(?:\\.\\d+)?|\\.\\d+)";
    private static final java.util.regex.Pattern CALC =
            java.util.regex.Pattern.compile("\\s*(" + NUM + ")\\s*([+\\-*/])\\s*(" + NUM + ")\\s*");
    private static final java.util.regex.Pattern PLAIN_NUMBER =
            java.util.regex.Pattern.compile("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?");

    public static double evaluate(String input) {
        java.util.regex.Matcher m = CALC.matcher(input == null ? "" : input);
        if (!m.matches())
            throw new IllegalArgumentException(
                    "Format tidak valid. Gunakan: angka operator angka, contoh 12 * 4 (operator: + - * /).");
        double left = parseFinite(m.group(1));
        double right = parseFinite(m.group(3));
        double result;
        switch (m.group(2)) {
            case "+":
                result = left + right;
                break;
            case "-":
                result = left - right;
                break;
            case "*":
                result = left * right;
                break;
            case "/":
                if (right == 0) {
                    throw new IllegalArgumentException("Tidak bisa membagi dengan nol.");
                }
                result = left / right;
                break;
            default:
                throw new IllegalArgumentException("Operator tidak valid.");
        }
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Hasil terlalu besar untuk ditampilkan.");
        }
        return result;
    }

    public static double parseFinite(String s) {
        String t = s == null ? "" : s.trim();
        if (!PLAIN_NUMBER.matcher(t).matches())
            throw new IllegalArgumentException("Masukkan angka yang valid.");
        double v = Double.parseDouble(t);
        if (Double.isNaN(v) || Double.isInfinite(v))
            throw new IllegalArgumentException("Angka terlalu besar.");
        return v;
    }

    public static String convertMeters(String input) {
        double v = parseFinite(input);
        double cm = v * 100, km = v / 1000;
        if (Double.isInfinite(cm))
            throw new IllegalArgumentException("Angka terlalu besar.");
        return v + " m = " + cm + " cm = " + km + " km";
    }

    private static final class MiniApp {
        private final String title;
        private final Supplier<? extends JComponent> content;
        private final boolean transparent;

        private MiniApp(String title, Supplier<? extends JComponent> content, boolean transparent) {
            this.title = title;
            this.content = content;
            this.transparent = transparent;
        }
    }
}
