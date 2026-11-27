package model;

import java.util.*;

public class WordSense {
    private String partOfSpeech;
    private List<String> meanings = new ArrayList<String>();

    public WordSense(String pos) {
        partOfSpeech = pos == null ? "lainnya" : pos;
    }

    public String getPartOfSpeech() {
        return partOfSpeech;
    }

    public List<String> getMeanings() {
        return meanings;
    }

    public void addMeaning(String s) {
        if (s != null && !s.trim().isEmpty() && !meanings.contains(s.trim()))
            meanings.add(s.trim());
    }
}
