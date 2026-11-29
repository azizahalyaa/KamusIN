package service;

import model.*;
import structure.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class DictionaryService {
    private ManualHashMap<DictionaryEntry> map = new ManualHashMap<DictionaryEntry>();
    private RedBlackTree tree = new RedBlackTree();
    private int lines = 0, accepted = 0, skipped = 0;

    /** Rapikan teks: spasi di pinggir dibuang dan spasi ganda dirapatkan. */
    public static String clean(String s) {
        return s == null ? "" : s.replaceAll("[\\s\\u00A0]+", " ").trim();
    }

    /** Kunci pencarian: hasil clean() dalam huruf kecil. Dipakai HashMap, saran, dan keyword. */
    public static String normalize(String s) {
        return clean(s).toLowerCase(Locale.ROOT);
    }

    /**
     * Memuat dataset JSONL. Kalau file kosong atau tidak ada satu pun entri valid,
     * method ini melempar IOException (status "gagal") dan data lama tidak diubah.
     */
    @SuppressWarnings("unchecked")
    public void load(File file) throws IOException {
        // Bangun ke struktur baru dulu; baru dipakai kalau hasilnya valid.
        ManualHashMap<DictionaryEntry> newMap = new ManualHashMap<DictionaryEntry>();
        RedBlackTree newTree = new RedBlackTree();
        int newLines = 0, newAccepted = 0, newSkipped = 0;

        BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;
                newLines++;
                try {
                    Object obj = MiniJson.parse(line);
                    if (!(obj instanceof Map)) {
                        newSkipped++;
                        continue;
                    }
                    Map<String, Object> o = (Map<String, Object>) obj;
                    String word = clean(str(o.get("word")));
                    if (word.isEmpty()) {
                        newSkipped++;
                        continue;
                    }
                    String lang = str(o.get("lang_code"));
                    if (lang != null && !lang.equalsIgnoreCase("id")) {
                        newSkipped++;
                        continue;
                    }
                    String pos = str(o.get("pos"));
                    List<String> meanings = new ArrayList<String>();
                    Object ss = o.get("senses");
                    if (ss instanceof List)
                        for (Object so : (List<?>) ss)
                            if (so instanceof Map) {
                                Object gl = ((Map<?, ?>) so).get("glosses");
                                if (gl instanceof List)
                                    for (Object g : (List<?>) gl)
                                        if (g instanceof String && !clean((String) g).isEmpty())
                                            meanings.add(((String) g).trim());
                            }
                    if (meanings.isEmpty()) {
                        newSkipped++;
                        continue;
                    }
                    String key = normalize(word);
                    DictionaryEntry e = newMap.get(key);
                    if (e == null) {
                        e = new DictionaryEntry(word);
                        newTree.insert(word); // sekali per kata, jadi MA dan Ma tidak dobel
                    }
                    e.addSense(pos, meanings);
                    newMap.put(key, e);
                    newAccepted++;
                } catch (RuntimeException ex) {
                    newSkipped++;
                }
            }
        } finally {
            br.close();
        }

        if (newMap.size() == 0) {
            if (newLines == 0)
                throw new IOException("File dataset kosong");
            throw new IOException("Dataset tidak punya entri valid (" + newLines + " baris dibaca, "
                    + newSkipped + " dilewati)");
        }
        map = newMap;
        tree = newTree;
        lines = newLines;
        accepted = newAccepted;
        skipped = newSkipped;
    }

    private String str(Object o) {
        return o instanceof String ? (String) o : null;
    }

    public DictionaryEntry find(String word) {
        return map.get(normalize(word));
    }

    public List<String> suggestions(String prefix) {
        return tree.startsWith(clean(prefix), 20);
    }

    public int size() {
        return map.size();
    }

    public int getLines() {
        return lines;
    }

    public int getAccepted() {
        return accepted;
    }

    public int getSkipped() {
        return skipped;
    }
}
