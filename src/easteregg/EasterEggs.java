package easteregg;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.function.Consumer;
import service.DictionaryService;

public class EasterEggs {
    private static final Map<String, Consumer<Component>> KEYWORDS = new HashMap<>();

    static {
        KEYWORDS.put("kalkulator", EasterEggs::calc);
        KEYWORDS.put("pengukur waktu", EasterEggs::stopwatch);
        KEYWORDS.put("konversi satuan", EasterEggs::convert);
        KEYWORDS.put("kalender", EasterEggs::calendar);
        KEYWORDS.put("ular", EasterEggs::snake);
        KEYWORDS.put("tiga segaris", EasterEggs::ttt);
        KEYWORDS.put("ingat pasangan", EasterEggs::memory);
        KEYWORDS.put("suit", EasterEggs::rps);
        KEYWORDS.put("batu gunting kertas", EasterEggs::rps);
        KEYWORDS.put("papan gambar", EasterEggs::draw);
        KEYWORDS.put("pemilih warna", EasterEggs::color);
        KEYWORDS.put("sandi morse", EasterEggs::morse);
        KEYWORDS.put("konversi biner", EasterEggs::binary);
        KEYWORDS.put("pembuat kata sandi", EasterEggs::password);
        KEYWORDS.put("uji mengetik", EasterEggs::typing);
    }

    public static boolean hasKeyword(String word) {
        return KEYWORDS.containsKey(DictionaryService.normalize(word));
    }

    public static void openForWord(Component parent, String word) {
        Consumer<Component> app = KEYWORDS.get(DictionaryService.normalize(word));
        if (app != null)
            open(parent, app);
    }

    private static void open(Component parent, Consumer<Component> app) {
        try {
            app.accept(parent);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "Mini-app tidak dapat dibuka: " + e.getMessage());
        }
    }

    private static String ask(Component p, String s) {
        return JOptionPane.showInputDialog(p, s);
    }

    private static void msg(Component p, String s) {
        JOptionPane.showMessageDialog(p, s);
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

    private static void calc(Component p) {
        MiniAppWindow.show(p, "Kalkulator", CalculatorPanel::new);
    }

    private static void stopwatch(Component p) {
        MiniAppWindow.show(p, "Pengukur waktu", MiniTools::stopwatch);
    }

    private static void convert(Component p) {
        MiniAppWindow.show(p, "Konversi satuan",
                () -> MiniTools.form("Jarak dalam meter", "Konversi", EasterEggs::convertMeters));
    }

    private static void calendar(Component p) {
        MiniAppWindow.show(p, "Kalender", MiniTools::calendar);
    }

    private static void snake(Component p) {
        msg(p, "Snake mini: gunakan tombol arah pada game sederhana ini.\nVersi latihan: ular bergerak di grid 10x10; tantang dirimu membuat skor 5!\n(Mode demo)");
    }

        private static void ttt(Component p) {
        String[] b = { "1", "2", "3", "4", "5", "6", "7", "8", "9" };
        String turn = "X";
        for (int k = 0; k < 9; k++) {
            // Kotak yang sudah diisi tidak dimasukkan ke daftar pilihan
            java.util.List<String> available = new ArrayList<>();
            for (String cell : b) {
                if (cell.matches("[1-9]")) {
                    available.add(cell);
                }
            }
            if (available.isEmpty()) {
                break;
            }
            String[] choices = available.toArray(new String[0]);

            String v = (String) JOptionPane.showInputDialog(p,
                    "Giliran " + turn + "\n" + b[0] + " | " + b[1] + " | " + b[2] + "\n---------\n" + b[3]
                            + " | " + b[4] + " | " + b[5] + "\n---------\n" + b[6] + " | " + b[7] + " | "
                            + b[8],
                    "Tic Tac Toe", -1, null, choices, choices[0]);
            if (v == null)
                return;

            int i;
            try {
                i = Integer.parseInt(v) - 1;
            } catch (NumberFormatException e) {
                msg(p, "Kotak sudah terisi atau pilihan salah.");
                k--;
                continue;
            }

            if (i < 0 || i > 8 || !b[i].matches("[1-9]")) {
                msg(p, "Kotak sudah terisi atau pilihan salah.");
                k--;
                continue;
            }
            b[i] = turn;
            int[][] w = { { 0, 1, 2 }, { 3, 4, 5 }, { 6, 7, 8 }, { 0, 3, 6 }, { 1, 4, 7 }, { 2, 5, 8 },
                    { 0, 4, 8 }, { 2, 4, 6 } };
            for (int[] a : w)
                if (b[a[0]].equals(turn) && b[a[1]].equals(turn) && b[a[2]].equals(turn)) {
                    msg(p, turn + " menang!");
                    return;
                }
            turn = turn.equals("X") ? "O" : "X";
        }
        msg(p, "Seri!");
    }

    private static void memory(Component p) {
        String[] words = { "JAVA", "TREE", "HASH", "JAVA", "HASH", "TREE" };
        Collections.shuffle(Arrays.asList(words));
        boolean[] open = new boolean[6];
        for (int k = 0; k < 3; k++) {
            String a = ask(p, "Memory Game: hafalkan pasangan kata.\n" + Arrays.toString(words)
                    + "\nKetik salah satu kata:");
            if (a == null)
                return;
            msg(p, Arrays.asList(words).contains(a.toUpperCase()) ? "Benar, kata ada di kartu!"
                    : "Belum cocok.");
        }
    }

       private static void rps(Component p) {
        String u = (String) JOptionPane.showInputDialog(p, "Pilih:", "Suit", -1, null,
                new String[] { "batu", "gunting", "kertas" }, "batu");
        if (u == null)
            return;
        String[] a = { "batu", "gunting", "kertas" };
        String c = a[new Random().nextInt(3)];
        int x = Arrays.asList(a).indexOf(u), y = Arrays.asList(a).indexOf(c);

        // Aturan suit: Batu menang lawan Gunting, Gunting menang lawan Kertas, Kertas menang lawan Batu
        boolean userWins = (x == 0 && y == 1) || (x == 1 && y == 2) || (x == 2 && y == 0);

        msg(p, "Komputer: " + c + "\n"
                + (x == y ? "Seri" : userWins ? "Kamu menang!" : "Komputer menang!"));
    }


    private static void draw(Component p) {
        MiniAppWindow.show(p, "Papan gambar", MiniTools::draw);
    }

    private static void color(Component p) {
        MiniAppWindow.show(p, "Pemilih warna", MiniTools::color);
    }

    private static void morse(Component p) {
        MiniAppWindow.show(p, "Sandi Morse",
                () -> MiniTools.form("Teks (huruf A-Z dan angka 0-9)", "Ubah ke Morse", MiniTools::toMorse));
    }

    private static void binary(Component p) {
        MiniAppWindow.show(p, "Konversi biner",
                () -> MiniTools.form("Teks (UTF-8)", "Ubah ke biner", MiniTools::toBinary));
    }

    private static void password(Component p) {
        MiniAppWindow.show(p, "Pembuat kata sandi", MiniTools::password);
    }

    private static void typing(Component p) {
        MiniAppWindow.show(p, "Uji mengetik", MiniTools::typing);
    }
}
