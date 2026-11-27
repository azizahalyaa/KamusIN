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
            i += 4;
            return Boolean.TRUE;
        }
        if (c == 'f') {
            i += 5;
            return Boolean.FALSE;
        }
        if (c == 'n') {
            i += 4;
            return null;
        }
        return number();
    }

    private Map<String, Object> object() {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        i++;
        ws();
        if (i < s.length() && s.charAt(i) == '}') {
            i++;
            return m;
        }
        while (true) {
            ws();
            String k = string();
            ws();
            i++;
            Object v = value();
            m.put(k, v);
            ws();
            char c = s.charAt(i++);
            if (c == '}')
                return m;
        }
    }

    private List<Object> array() {
        List<Object> a = new ArrayList<Object>();
        i++;
        ws();
        if (i < s.length() && s.charAt(i) == ']') {
            i++;
            return a;
        }
        while (true) {
            a.add(value());
            ws();
            char c = s.charAt(i++);
            if (c == ']')
                return a;
        }
    }

    private String string() {
        StringBuilder b = new StringBuilder();
        i++;
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '\"')
                return b.toString();
            if (c == '\\') {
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
                    b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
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
        try {
            return n.indexOf('.') >= 0 || n.indexOf('e') >= 0 || n.indexOf('E') >= 0 ? Double.valueOf(n)
                    : Long.valueOf(n);
        } catch (Exception e) {
            throw new IllegalArgumentException("Angka JSON tidak valid");
        }
    }
}
