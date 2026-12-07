package dev.multilang.search;

import dev.multilang.config.MultiLangConfig;
import net.minecraft.client.searchtree.RefreshableSearchTree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecondLanguageSearchTreeTest {
    private static final List<String> CONTENTS = List.of("apple", "bread", "carrot", "diamond");
    private static final Map<String, List<String>> TERMS = Map.of(
            "apple", List.of("apple", "manzana"),
            "bread", List.of("bread", "pan"),
            "carrot", List.of("carrot", "zanahoria"),
            "diamond", List.of("diamond", "diamante"));

    @TempDir
    Path dir;

    /** Stands in for the vanilla tree: plain substring match on the entry itself. */
    private static final RefreshableSearchTree<String> BASE = query ->
            CONTENTS.stream().filter(entry -> entry.contains(query)).toList();

    private SecondLanguageSearchTree<String> tree;

    @BeforeEach
    void setUp() {
        MultiLangConfig.load(dir);
        setLanguage("es_es");
        tree = new SecondLanguageSearchTree<>(BASE, CONTENTS, TERMS::get);
    }

    private static void setLanguage(String code) {
        MultiLangConfig.Data data = MultiLangConfig.get();
        data.targetLanguage = code;
        MultiLangConfig.set(data);
        SearchTerms.invalidate();
    }

    @Test
    void findsBySecondLanguageName() {
        assertEquals(List.of("carrot"), tree.search("zanaho"));
    }

    @Test
    void keepsVanillaOrderWhenMerging() {
        // "an": vanilla finds "diamond"; Spanish adds "apple" (manzana), "bread" (pan) and "carrot" (zanahoria).
        assertEquals(List.of("apple", "bread", "carrot", "diamond"), tree.search("an"));
    }

    @Test
    void searchIsCaseInsensitive() {
        assertEquals(List.of("apple"), tree.search("MANZ"));
    }

    @Test
    void idSearchesGoToVanillaOnly() {
        assertEquals(List.of(), tree.search("minecraft:pan"));
    }

    @Test
    void noSecondLanguageMeansVanillaResults() {
        setLanguage(MultiLangConfig.NO_LANGUAGE);
        assertEquals(List.of(), tree.search("zanaho"));
        assertEquals(List.of("diamond"), tree.search("diam"));
    }
}
