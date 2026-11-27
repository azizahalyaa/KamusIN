package service;

import model.*;
import structure.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class DictionaryService {
    private ManualHashMap<DictionaryEntry> map = new ManualHashMap<DictionaryEntry>();
    private RedBlackTree tree = new RedBlackTree();
    private int lines = 0, accepted = 0;

    @SuppressWarnings("unchecked")
    public void load(File file) throws IOException {
        BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = br.readLine()) != null) {
                lines++;
                try {
                    Object obj = MiniJson.parse(line);
                    if (!(obj instanceof Map))
                        continue;
                    Map<String, Object> o = (Map<String, Object>) obj;
                    String word = str(o.get("word"));
                    if (word == null || word.trim().isEmpty())
                        continue;
                    String lang = str(o.get("lang_code"));
                    if (lang != null && !lang.equalsIgnoreCase("id"))
                        continue;
                    String pos = str(o.get("pos"));
                    List<String> meanings = new ArrayList<String>();
                    Object ss = o.get("senses");
                    if (ss instanceof List)
                        for (Object so : (List<?>) ss)
                            if (so instanceof Map) {
                                Object gl = ((Map<?, ?>) so).get("glosses");
                                if (gl instanceof List)
                                    for (Object g : (List<?>) gl)
                                        if (g instanceof String)
                                            meanings.add((String) g);
                            }
                    if (meanings.isEmpty())
                        continue;
                    String key = word.toLowerCase(Locale.ROOT);
                    DictionaryEntry e = map.get(key);
                    if (e == null)
                        e = new DictionaryEntry(word);
                    e.addSense(pos, meanings);
                    map.put(key, e);
                    tree.insert(word);
                    accepted++;
                } catch (RuntimeException ignored) {
                }
            }
        } finally {
            br.close();
        }
    }

    private String str(Object o) {
        return o instanceof String ? (String) o : null;
    }

    public DictionaryEntry find(String word) {
        return map.get(word.trim().toLowerCase(Locale.ROOT));
    }

    public List<String> suggestions(String prefix) {
        return tree.startsWith(prefix.trim(), 20);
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
}
