package service;

import easteregg.EasterEggs;
import easteregg.EasterEggs.MiniApp;
import model.*;
import structure.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class DictionaryService {
    private ManualHashMap<DictionaryEntry, MiniApp> map = new ManualHashMap<DictionaryEntry, MiniApp>();
    private RedBlackTree<Void, Void> tree = new RedBlackTree<>();
    private int wordCount;
    private int lines = 0, accepted = 0, skipped = 0;

    /** Rapikan teks: spasi di pinggir dibuang dan spasi ganda dirapatkan. */
    public static String clean(String s) {
        return s == null ? "" : s.replaceAll("[\\s\\u00A0]+", " ").trim();
    }

    /** Kunci pencarian: hasil clean() dalam huruf kecil. Dipakai HashMap, saran, dan keyword. */
    public static String normalize(String s) {
        return clean(s).toLowerCase(Locale.ROOT);
    }

    public void load(File file) throws IOException {
        ManualHashMap<DictionaryEntry, MiniApp> newMap = new ManualHashMap<>();
        RedBlackTree<Void, Void> newTree = new RedBlackTree<>();
        int newLines = 0;
        int newAccepted = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                newLines++;
                Object row;
                try {
                    row = MiniJson.parse(line);
                } catch (IllegalArgumentException ex) {
                    continue;
                }
                if (!(row instanceof Map)) {
                    continue;
                }

                Map<?, ?> record = (Map<?, ?>) row;
                String word = clean(str(record.get("word")));
                String language = str(record.get("lang_code"));
                if (word.isEmpty() || (language != null && !language.equalsIgnoreCase("id"))) {
                    continue;
                }
                List<String> meanings = readMeanings(record.get("senses"));
                if (meanings.isEmpty()) {
                    continue;
                }

                String key = normalize(word);
                DictionaryEntry entry = newMap.get(key);
                if (entry == null) {
                    entry = new DictionaryEntry(word);
                    newMap.put(key, entry);
                    newTree.insert(word);
                }
                entry.addSense(str(record.get("pos")), meanings);
                newAccepted++;
            }
        }

        int newSkipped = newLines - newAccepted;
        if (newAccepted == 0) {
            if (newLines == 0) {
                throw new IOException("File dataset kosong");
            }
            throw new IOException("Dataset tidak punya entri valid (" + newLines + " baris dibaca, "
                    + newSkipped + " dilewati)");
        }

        // Keep the previous dataset if the replacement could not be loaded.
        int newWordCount = newMap.size();
        EasterEggs.register(newMap);
        map = newMap;
        wordCount = newWordCount;
        tree = newTree;
        lines = newLines;
        accepted = newAccepted;
        skipped = newSkipped;
    }

    private static List<String> readMeanings(Object senses) {
        List<String> meanings = new ArrayList<>();
        if (!(senses instanceof List)) {
            return meanings;
        }
        for (Object sense : (List<?>) senses) {
            if (!(sense instanceof Map)) {
                continue;
            }
            Object glosses = ((Map<?, ?>) sense).get("glosses");
            if (!(glosses instanceof List)) {
                continue;
            }
            for (Object gloss : (List<?>) glosses) {
                if (gloss instanceof String && !clean((String) gloss).isEmpty()) {
                    meanings.add(((String) gloss).trim());
                }
            }
        }
        return meanings;
    }


    private static String str(Object value) {
        return value instanceof String ? (String) value : null;
    }

    public DictionaryEntry find(String word) {
        return map.get(normalize(word));
    }

    public RedBlackTree.Node<DictionaryEntry, MiniApp> findNode(String word) {
        return map.findNode(normalize(word));
    }

    public List<String> suggestions(String prefix) {
        return tree.startsWith(clean(prefix), 20);
    }

    public int size() {
        return wordCount;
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
