package dev.multilang.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MultiLangConfigTest {
    @TempDir
    Path dir;

    private Path file() {
        return dir.resolve("multilang.json");
    }

    @Test
    void missingFileWritesDefaults() {
        MultiLangConfig.load(dir);
        assertTrue(Files.exists(file()));
        assertEquals(MultiLangConfig.DEFAULT_LANGUAGE, MultiLangConfig.targetLanguage());
        assertEquals(ModifierKey.SHIFT, MultiLangConfig.enchantmentKey());
        assertTrue(MultiLangConfig.enabled());
        assertFalse(MultiLangConfig.hasTargetLanguage()); // no second language until one is picked
    }

    @Test
    void savedChangesLoadBack() {
        MultiLangConfig.load(dir);
        MultiLangConfig.Data data = MultiLangConfig.get();
        data.targetLanguage = "ja_jp";
        data.enchantmentKey = ModifierKey.ALWAYS;
        data.popupIntegration = false;
        data.hideMainLanguage = true;
        MultiLangConfig.set(data);

        MultiLangConfig.load(dir);
        assertEquals("ja_jp", MultiLangConfig.targetLanguage());
        assertTrue(MultiLangConfig.hasTargetLanguage());
        assertEquals(ModifierKey.ALWAYS, MultiLangConfig.enchantmentKey());
        assertFalse(MultiLangConfig.popupIntegration());
        assertTrue(MultiLangConfig.hideMainLanguage());
    }

    @Test
    void toggleHideMainLanguageFlipsAndSaves() {
        MultiLangConfig.load(dir);
        assertFalse(MultiLangConfig.hideMainLanguage());
        assertTrue(MultiLangConfig.toggleHideMainLanguage());

        MultiLangConfig.load(dir);
        assertTrue(MultiLangConfig.hideMainLanguage());
        assertFalse(MultiLangConfig.toggleHideMainLanguage());
        assertFalse(MultiLangConfig.hideMainLanguage());
    }

    @Test
    void handEditedValuesAreRepaired() throws IOException {
        Files.writeString(file(), "{\"targetLanguage\": \"  DE_DE \", \"enchantmentKey\": \"SUPER\"}");
        MultiLangConfig.load(dir);
        assertEquals("de_de", MultiLangConfig.targetLanguage());
        assertEquals(ModifierKey.SHIFT, MultiLangConfig.enchantmentKey());
        assertTrue(MultiLangConfig.enabled()); // missing option keeps its default
    }

    @Test
    void brokenFileFallsBackToDefaults() throws IOException {
        Files.writeString(file(), "{ not json");
        MultiLangConfig.load(dir);
        assertEquals(MultiLangConfig.DEFAULT_LANGUAGE, MultiLangConfig.targetLanguage());
    }

    @Test
    void getReturnsACopy() {
        MultiLangConfig.load(dir);
        MultiLangConfig.get().targetLanguage = "fr_fr";
        assertEquals(MultiLangConfig.DEFAULT_LANGUAGE, MultiLangConfig.targetLanguage());
    }
}
