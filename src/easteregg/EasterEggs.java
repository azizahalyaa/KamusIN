package easteregg;

import java.awt.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import service.DictionaryService;

public final class EasterEggs {
    private static final Map<String, MiniApp> KEYWORDS = new HashMap<>();

    static {
        register("awas", "Awas, ada Sule!", AwasPanel::new);
        register("kalkulator", "Kalkulator", CalculatorPanel::new);
        register("pengukur waktu", "Pengukur waktu", MiniTools::stopwatch);
        register("konversi satuan", "Konversi satuan",
                () -> MiniTools.form("Jarak dalam meter", "Konversi", EasterEggs::convertMeters));
        register("kalender", "Kalender", MiniTools::calendar);
        register("ular", "Permainan ular", MiniGames::snake);
        register("tiga segaris", "Tiga segaris", MiniGames::ticTacToe);
        register("ingat pasangan", "Ingat pasangan", MiniGames::memory);
        register("suit", "Suit", MiniGames::suit);
        KEYWORDS.put("batu gunting kertas", KEYWORDS.get("suit"));
        register("papan gambar", "Papan gambar", MiniTools::draw);
        register("pemilih warna", "Pemilih warna", MiniTools::color);
        register("sandi morse", "Sandi Morse",
                () -> MiniTools.form("Teks (huruf A-Z dan angka 0-9)", "Ubah ke Morse", MiniTools::toMorse));
        register("konversi biner", "Konversi biner",
                () -> MiniTools.form("Teks (UTF-8)", "Ubah ke biner", MiniTools::toBinary));
        register("pembuat kata sandi", "Pembuat kata sandi", MiniTools::password);
        register("uji mengetik", "Uji mengetik", MiniTools::typing);
    }

    private EasterEggs() {
    }

    private static void register(String word, String title, Supplier<? extends JComponent> content) {
        KEYWORDS.put(word, new MiniApp(title, content));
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
            MiniAppWindow.show(parent, app.title, app.content);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(parent, "Mini-app tidak dapat dibuka: " + ex.getMessage());
        }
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
        double v = parseFinite(m.group(1)), w = parseFinite(m.group(3));
        char op = m.group(2).charAt(0);
        if (op == '/' && w == 0)
            throw new IllegalArgumentException("Tidak bisa membagi dengan nol.");
        double r = op == '+' ? v + w : op == '-' ? v - w : op == '*' ? v * w : v / w;
        if (Double.isNaN(r) || Double.isInfinite(r))
            throw new IllegalArgumentException("Hasil terlalu besar untuk ditampilkan.");
        return r;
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

        private MiniApp(String title, Supplier<? extends JComponent> content) {
            this.title = title;
            this.content = content;
        }
    }
}
