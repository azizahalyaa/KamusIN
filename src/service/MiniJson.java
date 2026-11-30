package service;

import java.util.*;

/** Parser JSON kecil mandiri agar proyek tidak membutuhkan library eksternal. */
public class MiniJson {
    private final String s;
    private int i = 0;

    private MiniJson(String s) {
        this.s = s;
    }

    public static Object parse(String s) {
        MiniJson p = new MiniJson(s);
        Object v = p.value();
        p.ws();
        if (p.i != s.length())
            throw new IllegalArgumentException("JSON memiliki karakter tambahan");
        return v;
    }

    private void ws() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i)))
            i++;
    }

    private char peek() {
        if (i >= s.length())
            throw new IllegalArgumentException("JSON berakhir terlalu cepat");
        return s.charAt(i);
    }

    private char next() {
        char c = peek();
        i++;
        return c;
    }

    private void expect(char c) {
        if (next() != c)
            throw new IllegalArgumentException("JSON salah format: diharapkan '" + c + "'");
    }

    private void literal(String word) {
        if (!s.startsWith(word, i))
            throw new IllegalArgumentException("Nilai JSON tidak valid");
        i += word.length();
    }

    private Object value() {
        ws();
        if (i >= s.length())
            throw new IllegalArgumentException("JSON kosong");
        char c = s.charAt(i);
        if (c == '{')
            return object();
        if (c == '[')
            return array();
        if (c == '\"')
            return string();
        if (c == 't') {
            literal("true");
            return Boolean.TRUE;
        }
        if (c == 'f') {
            literal("false");
            return Boolean.FALSE;
        }
        if (c == 'n') {
            literal("null");
            return null;
        }
        return number();
    }

    private Map<String, Object> object() {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        i++; // {
        ws();
        if (peek() == '}') {
            i++;
            return m;
        }
        while (true) {
            ws();
            String k = string();
            ws();
            expect(':');
            Object v = value();
            m.put(k, v);
            ws();
            char c = next();
            if (c == '}')
                return m;
            if (c != ',')
                throw new IllegalArgumentException("Objek JSON salah format: diharapkan ',' atau '}'");
        }
    }

    private List<Object> array() {
        List<Object> a = new ArrayList<Object>();
        i++; // [
        ws();
        if (peek() == ']') {
            i++;
            return a;
        }
        while (true) {
            a.add(value());
            ws();
            char c = next();
            if (c == ']')
                return a;
            if (c != ',')
                throw new IllegalArgumentException("Array JSON salah format: diharapkan ',' atau ']'");
        }
    }

    private String string() {
        if (peek() != '\"')
            throw new IllegalArgumentException("String JSON harus diawali tanda kutip");
        i++;
        StringBuilder b = new StringBuilder();
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '\"')
                return b.toString();
            if (c < 0x20)
                throw new IllegalArgumentException("Karakter kontrol tidak boleh ada di dalam string JSON");
            if (c == '\\') {
                if (i >= s.length())
                    break;
                char e = s.charAt(i++);
                switch (e) {
                case '"':
                case '\\':
                case '/':
                    b.append(e);
                    break;
                case 'b':
                    b.append('\b');
                    break;
                case 'f':
                    b.append('\f');
                    break;
                case 'n':
                    b.append('\n');
                    break;
                case 'r':
                    b.append('\r');
                    break;
                case 't':
                    b.append('\t');
                    break;
                case 'u':
                    if (i + 4 > s.length())
                        throw new IllegalArgumentException("Escape \\u tidak lengkap");
                    int cp = 0;
                    for (int k = 0; k < 4; k++) {
                        int d = Character.digit(s.charAt(i + k), 16);
                        if (d < 0)
                            throw new IllegalArgumentException("Escape \\u tidak valid");
                        cp = cp * 16 + d;
                    }
                    b.append((char) cp);
                    i += 4;
                    break;
                default:
                    throw new IllegalArgumentException("Escape JSON tidak valid");
                }
            } else
                b.append(c);
        }
        throw new IllegalArgumentException("String JSON belum ditutup");
    }

    private Number number() {
        int start = i;
        while (i < s.length() && "-+0123456789.eE".indexOf(s.charAt(i)) >= 0)
            i++;
        String n = s.substring(start, i);
        if (!n.matches("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?"))
            throw new IllegalArgumentException("Angka JSON tidak valid");
        try {
            if (n.indexOf('.') >= 0 || n.indexOf('e') >= 0 || n.indexOf('E') >= 0) {
                return Double.valueOf(n);
            }
            return Long.valueOf(n);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Angka JSON tidak valid");
        }
    }
}
