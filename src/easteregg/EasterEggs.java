package easteregg;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.function.Consumer;

public class EasterEggs {
    private static final Map<String, Consumer<Component>> KEYWORDS =
            Collections.singletonMap("kalkulator", EasterEggs::calc);

    private static final String[] NAMES = { "Kalkulator", "Stopwatch", "Konverter satuan", "Kalender",
            "Snake", "Tic Tac Toe", "Memory Game", "Batu Gunting Kertas", "Papan gambar", "Pemilih warna",
            "Penerjemah Morse", "Konverter biner", "Password generator", "Typing speed test" };

    public static void show(Component parent) {
        String pick = (String) JOptionPane.showInputDialog(parent, "Pilih mini-app KamusIN:",
                "KamusIN Easter Eggs", JOptionPane.PLAIN_MESSAGE, null, NAMES, NAMES[0]);
        if (pick == null)
            return;
        int n = Arrays.asList(NAMES).indexOf(pick);
        open(parent, component -> run(component, n));
    }

    public static void openForWord(Component parent, String word) {
        Consumer<Component> app = KEYWORDS.get(word.trim().toLowerCase(Locale.ROOT));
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

    private static void run(Component p, int n) {
        switch (n) {
        case 0:
            calc(p);
            break;
        case 1:
            stopwatch(p);
            break;
        case 2:
            convert(p);
            break;
        case 3:
            calendar(p);
            break;
        case 4:
            snake(p);
            break;
        case 5:
            ttt(p);
            break;
        case 6:
            memory(p);
            break;
        case 7:
            rps(p);
            break;
        case 8:
            draw(p);
            break;
        case 9:
            color(p);
            break;
        case 10:
            morse(p);
            break;
        case 11:
            binary(p);
            break;
        case 12:
            password(p);
            break;
        case 13:
            typing(p);
            break;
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
        String a = ask(p, "Masukkan operasi sederhana (contoh 12 * 4):");
        if (a == null)
            return;
        try {
            msg(p, "Hasil: " + evaluate(a));
        } catch (IllegalArgumentException e) {
            msg(p, e.getMessage());
        }
    }

    private static void stopwatch(Component p) {
        final long start = System.currentTimeMillis();
        final javax.swing.Timer t = new javax.swing.Timer(100, e -> {
        });
        JOptionPane pane = new JOptionPane("Tekan OK untuk menghentikan stopwatch.",
                JOptionPane.INFORMATION_MESSAGE);
        JDialog d = pane.createDialog(p, "Stopwatch");
        t.start();
        d.setVisible(true);
        t.stop();
        msg(p, "Waktu: " + ((System.currentTimeMillis() - start) / 1000.0) + " detik");
    }

    private static void convert(Component p) {
        String s = ask(p, "Masukkan nilai dalam meter:");
        if (s == null)
            return;
        try {
            msg(p, convertMeters(s));
        } catch (IllegalArgumentException e) {
            msg(p, e.getMessage());
        }
    }

    private static void calendar(Component p) {
        java.time.LocalDate d = java.time.LocalDate.now();
        msg(p, "Tanggal hari ini: " + d + "\n" + d.getDayOfWeek());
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
        JFrame f = new JFrame("Papan Gambar");
        f.setSize(500, 350);
        f.setLocationRelativeTo(p);
        JPanel panel = new JPanel() {
            java.util.List<Point> pts = new ArrayList<Point>();
            {
                addMouseMotionListener(new MouseMotionAdapter() {
                    public void mouseDragged(MouseEvent e) {
                        pts.add(e.getPoint());
                        repaint();
                    }
                });
            }

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                for (Point q : pts)
                    g.fillOval(q.x, q.y, 5, 5);
            }
        };
        f.add(panel);
        f.setVisible(true);
    }

    private static void color(Component p) {
        Color c = JColorChooser.showDialog(p, "Pilih warna", Color.BLUE);
        if (c != null)
            msg(p, "RGB: " + c.getRed() + ", " + c.getGreen() + ", " + c.getBlue());
    }

    private static void morse(Component p) {
        String s = ask(p, "Masukkan teks untuk diubah ke Morse:");
        if (s == null)
            return;
        String abc = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String[] m = { ".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..", ".---", "-.-", ".-..",
                "--", "-.", "---", ".--.", "--.-", ".-.", "...", "-", "..-", "...-", ".--", "-..-", "-.--",
                "--..", "-----", ".----", "..---", "...--", "....-", ".....", "-....", "--...", "---..",
                "----." };
        StringBuilder b = new StringBuilder();
        for (char ch : s.toUpperCase().toCharArray()) {
            int i = abc.indexOf(ch);
            b.append(i >= 0 ? m[i] : "/").append(' ');
        }
        msg(p, b.toString());
    }

    private static void binary(Component p) {
        String s = ask(p, "Masukkan teks untuk dikonversi ke biner:");
        if (s == null)
            return;
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray())
            b.append(String.format("%8s", Integer.toBinaryString(c)).replace(' ', '0')).append(' ');
        msg(p, b.toString());
    }

    private static void password(Component p) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";
        Random r = new Random();
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 16; i++)
            b.append(chars.charAt(r.nextInt(chars.length())));
        msg(p, "Password acak (16 karakter):\n" + b);
    }

    private static void typing(Component p) {
        String target = "KamusIN membantu belajar kosakata bahasa Inggris.";
        String s = ask(p, "Ketik kalimat berikut secepat mungkin:\n\n" + target);
        if (s != null)
            msg(p, "Jumlah karakter benar: " + common(s, target) + " / " + target.length());
    }

    private static int common(String a, String b) {
        int n = 0;
        for (int i = 0; i < Math.min(a.length(), b.length()); i++)
            if (a.charAt(i) == b.charAt(i))
                n++;
        return n;
    }
}