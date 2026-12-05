import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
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
        parserRejectsMalformedJson();
        emptyOrBrokenDatasetFailsToLoad();
        dictionaryCleansSpacesBlankMeaningsAndCaseDuplicates();
        englishOnlyDatasetCountsSkippedEntries();
        System.out.println("PASS: 8 dictionary unit tests");
    }

    private static void hashMapHandlesCollisionsAndUpdates() {
        ManualHashMap<Integer, String> map = new ManualHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        map.putGimmick("Aa", "popup");
        map.putGimmick("tools", "standalone popup");
        for (int i = 0; i < 5000; i++) {
            map.put("key-" + i, i);
        }
        map.put("Aa", 3);
        equals(3, map.get("Aa"), "updated key survives a collision");
        equals(2, map.get("BB"), "colliding key is kept");
        equals(4999, map.get("key-4999"), "lookup after resize");
        equals("popup", map.findNode("Aa").getGimmick(), "update and resize keep the gimmick");
        equals(null, map.findNode("BB").getGimmick(), "colliding key has its own gimmick slot");
        equals(null, map.get("tools"), "gimmick-only node has no dictionary value");
        equals("standalone popup", map.findNode("tools").getGimmick(), "gimmick-only node survives resize");
        equals(5003, map.size(), "update does not add a second key");
        equals(null, map.get("missing"), "unknown hash key");
    }

    private static void treeReturnsSortedAndLimitedSuggestions() {
        RedBlackTree<Void, Void> tree = new RedBlackTree<>();
        for (String word : Arrays.asList("rumah", "mau", "makan", "main", "mata", "makan")) {
            tree.insert(word);
        }
        equals(Arrays.asList("main", "makan", "mata", "mau"), tree.startsWith("ma", 10),
                "sorted suggestions with no exact duplicates");
        equals(Arrays.asList("main", "makan"), tree.startsWith("MA", 2), "prefix ignores case and honors limit");
        equals(0, tree.startsWith("zz", 5).size(), "unknown prefix");
        equals(Arrays.asList("main", "makan", "mata", "mau", "rumah"), tree.startsWith("", 10),
                "empty prefix returns words in order");
        equals(0, tree.startsWith("ma", 0).size(), "zero limit");
        tree.insert("IKAN");
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            equals(Arrays.asList("IKAN"), tree.startsWith("ik", 10), "prefix ignores system locale");
        } finally {
            Locale.setDefault(previous);
        }
    }

    private static void parserReadsNestedValuesAndEscapes() {
        Map<?, ?> parsed = (Map<?, ?>) MiniJson.parse("{\"senses\":[{\"glosses\":[\"caf\\u00e9\\ncoffee\"]}]}");
        List<?> senses = (List<?>) parsed.get("senses");
        Map<?, ?> sense = (Map<?, ?>) senses.get(0);
        equals(Arrays.asList("café\ncoffee"), sense.get("glosses"), "nested JSON and escaped text");
        equals(9007199254740993L, MiniJson.parse("9007199254740993"), "large integer keeps its precision");
        equals(1.25, MiniJson.parse("1.25"), "decimal is parsed as a double");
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
            equals(entry, dictionary.findNode("kalkulator").getValue(), "trigger node also holds the definition");
            equals(true, dictionary.findNode("kalkulator").getGimmick() != null, "trigger node holds a gimmick");
            equals(null, dictionary.find("pengukur waktu"), "standalone gimmick has no definition");
            equals(true, dictionary.findNode("pengukur waktu").getGimmick() != null, "standalone gimmick stays searchable");
            equals(1, entry.getSenses().size(), "same part of speech is merged");
            equals(Arrays.asList("calculator", "calculating machine"), entry.getSenses().get(0).getMeanings(),
                    "duplicate definitions are removed");
            equals(null, dictionary.find("calculator"), "English entry is filtered out");
            equals(4, dictionary.getLines(), "lines read");
            equals(2, dictionary.getAccepted(), "valid lines counted");
            equals(2, dictionary.getSkipped(), "malformed and non-Indonesian lines counted");

            Files.write(fixture, Arrays.asList("{broken"), StandardCharsets.UTF_8);
            try {
                dictionary.load(fixture.toFile());
                throw new AssertionError("Expected malformed replacement dataset to fail");
            } catch (IOException expected) {
                equals(entry, dictionary.find("kalkulator"), "failed reload keeps the previous entry");
                equals(Arrays.asList("kalkulator"), dictionary.suggestions("kal"), "failed reload keeps the index");
                equals(4, dictionary.getLines(), "failed reload keeps the previous counts");
            }
        } finally {
            Files.deleteIfExists(fixture);
        }
    }

    private static void parserRejectsMalformedJson() {
        rejects("{\"a\":1 \"b\":2}");   // koma antar pasangan hilang
        rejects("{\"a\" 1}");           // titik dua hilang
        rejects("{\"a\":1,}");          // koma berlebih di akhir objek
        rejects("{a:1}");               // kunci tanpa tanda kutip
        rejects("[1 2]");               // koma antar elemen hilang
        rejects("[1,2");                // array belum ditutup
        rejects("{\"a\":tru}");         // literal salah
        rejects("{\"a\":nope}");        // literal salah
        rejects("{\"a\":+5}");          // angka diawali plus
        rejects("{\"a\":01}");          // angka dengan nol di depan
        rejects("{\"a\":1.}");          // angka titik tanpa digit
        rejects("{\"a\":\"abc}");       // string belum ditutup
        rejects("{\"a\":\"\\u12G4\"}"); // escape unicode salah
        rejects("{\"a\":1}}");          // karakter tambahan
    }

    private static void emptyOrBrokenDatasetFailsToLoad() throws Exception {
        Path empty = Files.createTempFile("kamusin-empty-", ".jsonl");
        Path broken = Files.createTempFile("kamusin-broken-", ".jsonl");
        try {
            Files.write(broken, Arrays.asList("{broken", "bukan json"), StandardCharsets.UTF_8);
            expectLoadFailure(empty);
            expectLoadFailure(broken);
        } finally {
            Files.deleteIfExists(empty);
            Files.deleteIfExists(broken);
        }
    }

    private static void dictionaryCleansSpacesBlankMeaningsAndCaseDuplicates() throws Exception {
        Path fixture = Files.createTempFile("kamusin-clean-", ".jsonl");
        try {
            Files.write(fixture, Arrays.asList(
                    "{\"word\":\"  makan  \",\"lang_code\":\"id\",\"pos\":\"verb\",\"senses\":[{\"glosses\":[\"eat\"]}]}",
                    "{\"word\":\"MA\",\"lang_code\":\"id\",\"pos\":\"noun\",\"senses\":[{\"glosses\":[\"mother\"]}]}",
                    "{\"word\":\"Ma\",\"lang_code\":\"id\",\"pos\":\"noun\",\"senses\":[{\"glosses\":[\"mom\"]}]}",
                    "{\"word\":\"kosong\",\"lang_code\":\"id\",\"pos\":\"noun\",\"senses\":[{\"glosses\":[\"   \"]}]}"),
                    StandardCharsets.UTF_8);
            DictionaryService dictionary = new DictionaryService();
            dictionary.load(fixture.toFile());
            if (dictionary.find("makan") == null)
                throw new AssertionError("Word with spaces around it should be searchable");
            equals(null, dictionary.find("kosong"), "meaning that is only spaces is rejected");
            equals(2, dictionary.size(), "MA and Ma are one headword, blank-meaning entry is dropped");
            int ma = 0;
            for (String suggestion : dictionary.suggestions("ma")) {
                if (suggestion.equalsIgnoreCase("ma")) ma++;
            }
            equals(1, ma, "MA and Ma appear once in suggestions");
        } finally {
            Files.deleteIfExists(fixture);
        }
    }

    private static void englishOnlyDatasetCountsSkippedEntries() throws Exception {
        Path fixture = Files.createTempFile("kamusin-english-", ".jsonl");
        try {
            Files.write(fixture, Arrays.asList(
                    "{\"word\":\"calculator\",\"lang_code\":\"en\",\"pos\":\"noun\",\"senses\":[{\"glosses\":[\"calculator\"]}]}"),
                    StandardCharsets.UTF_8);
            DictionaryService dictionary = new DictionaryService();
            try {
                dictionary.load(fixture.toFile());
            } catch (IOException expected) {
                if (!expected.getMessage().contains("1 baris dibaca, 1 dilewati"))
                    throw new AssertionError("Unexpected message: " + expected.getMessage());
                return;
            }
            throw new AssertionError("English-only dataset should fail to load");
        } finally {
            Files.deleteIfExists(fixture);
        }
    }

    private static void rejects(String json) {
        try {
            MiniJson.parse(json);
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Malformed JSON should be rejected: " + json);
    }

    private static void expectLoadFailure(Path file) throws Exception {
        DictionaryService dictionary = new DictionaryService();
        try {
            dictionary.load(file.toFile());
        } catch (IOException expected) {
            equals(0, dictionary.size(), "failed load leaves no entries");
            return;
        }
        throw new AssertionError("Empty or broken dataset should fail to load: " + file);
    }

    private static void equals(Object expected, Object actual, String check) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(check + ": expected " + expected + ", got " + actual);
        }
    }
}
