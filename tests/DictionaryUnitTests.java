import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import model.DictionaryEntry;
import service.DictionaryService;
import service.MiniJson;
import structure.ManualHashMap;
import structure.RedBlackTree;

public class DictionaryUnitTests {
    public static void main(String[] args) throws Exception {
        hashMapHandlesCollisionsAndUpdates();
        treeReturnsSortedAndLimitedSuggestions();
        parserReadsNestedValuesAndEscapes();
        dictionaryLoadsAndSearchesAJsonlFixture();
        System.out.println("PASS: 4 dictionary unit tests");
    }

    private static void hashMapHandlesCollisionsAndUpdates() {
        ManualHashMap<Integer> map = new ManualHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        for (int i = 0; i < 5000; i++) {
            map.put("key-" + i, i);
        }
        map.put("Aa", 3);
        equals(3, map.get("Aa"), "updated key survives a collision");
        equals(2, map.get("BB"), "colliding key is kept");
        equals(4999, map.get("key-4999"), "lookup after resize");
        equals(5002, map.size(), "update does not add a second key");
        equals(null, map.get("missing"), "unknown hash key");
    }

    private static void treeReturnsSortedAndLimitedSuggestions() {
        RedBlackTree tree = new RedBlackTree();
        for (String word : Arrays.asList("rumah", "mau", "makan", "main", "mata", "makan")) {
            tree.insert(word);
        }
        equals(Arrays.asList("main", "makan", "mata", "mau"), tree.startsWith("ma", 10),
                "sorted suggestions with no exact duplicates");
        equals(Arrays.asList("main", "makan"), tree.startsWith("MA", 2), "prefix ignores case and honors limit");
        equals(0, tree.startsWith("zz", 5).size(), "unknown prefix");
    }

    private static void parserReadsNestedValuesAndEscapes() {
        Map<?, ?> parsed = (Map<?, ?>) MiniJson.parse("{\"senses\":[{\"glosses\":[\"caf\\u00e9\\ncoffee\"]}]}");
        List<?> senses = (List<?>) parsed.get("senses");
        Map<?, ?> sense = (Map<?, ?>) senses.get(0);
        equals(Arrays.asList("café\ncoffee"), sense.get("glosses"), "nested JSON and escaped text");
    }

    private static void dictionaryLoadsAndSearchesAJsonlFixture() throws Exception {
        Path fixture = Files.createTempFile("kamusin-unit-", ".jsonl");
        try {
            Files.write(fixture, Arrays.asList(
                    "{\"word\":\"kalkulator\",\"lang_code\":\"id\",\"pos\":\"noun\",\"senses\":[{\"glosses\":[\"calculator\"]}]}",
                    "{broken",
                    "{\"word\":\"kalkulator\",\"lang_code\":\"id\",\"pos\":\"noun\",\"senses\":[{\"glosses\":[\"calculator\",\"calculating machine\"]}]}",
                    "{\"word\":\"calculator\",\"lang_code\":\"en\",\"pos\":\"noun\",\"senses\":[{\"glosses\":[\"calculator\"]}]}"),
                    StandardCharsets.UTF_8);
            DictionaryService dictionary = new DictionaryService();
            dictionary.load(fixture.toFile());
            DictionaryEntry entry = dictionary.find("  KALKULATOR  ");
            if (entry == null) throw new AssertionError("Expected kalkulator to match after trimming and changing case");
            equals(1, dictionary.size(), "one Indonesian headword");
            equals(1, entry.getSenses().size(), "same part of speech is merged");
            equals(Arrays.asList("calculator", "calculating machine"), entry.getSenses().get(0).getMeanings(),
                    "duplicate definitions are removed");
            equals(null, dictionary.find("calculator"), "English entry is filtered out");
        } finally {
            Files.deleteIfExists(fixture);
        }
    }

    private static void equals(Object expected, Object actual, String check) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(check + ": expected " + expected + ", got " + actual);
        }
    }
}
