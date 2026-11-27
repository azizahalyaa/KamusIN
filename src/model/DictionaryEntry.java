package model;

import java.util.*;

public class DictionaryEntry {
    private String word;
    private List<WordSense> senses = new ArrayList<WordSense>();

    public DictionaryEntry(String w) {
        word = w;
    }

    public String getWord() {
        return word;
    }

    public List<WordSense> getSenses() {
        return senses;
    }

    public void addSense(String pos, List<String> meanings) {
        WordSense target = null;
        for (WordSense s : senses)
            if (s.getPartOfSpeech().equalsIgnoreCase(pos == null ? "lainnya" : pos)) {
                target = s;
                break;
            }
        if (target == null) {
            target = new WordSense(pos);
            senses.add(target);
        }
        for (String m : meanings)
            target.addMeaning(m);
    }

    public String toDisplayString() {
        StringBuilder b = new StringBuilder("Kata: ").append(word).append("\n\n");
        for (WordSense s : senses) {
            b.append("[ ").append(s.getPartOfSpeech()).append(" ]\n");
            for (String m : s.getMeanings())
                b.append(" • ").append(m).append("\n");
            b.append("\n");
        }
        return b.toString();
    }
}
