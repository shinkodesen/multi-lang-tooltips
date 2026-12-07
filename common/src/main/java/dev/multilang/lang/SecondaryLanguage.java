package dev.multilang.lang;

import dev.multilang.MultiLang;
import dev.multilang.config.MultiLangConfig;
import dev.multilang.search.SearchTerms;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Holds a second translation table loaded from the game's own {@code lang/<code>.json} files
 * (vanilla assets plus every mod and resource pack that ships that language).
 * Reload it whenever client resources reload.
 */
public final class SecondaryLanguage {
    private static volatile @Nullable ClientLanguage language;

    private SecondaryLanguage() {}

    public static void reload(ResourceManager resourceManager) {
        load(resourceManager);
        SearchTerms.invalidate(); // search boxes re-read names in the new language
    }

    private static void load(ResourceManager resourceManager) {
        if (!MultiLangConfig.hasTargetLanguage()) {
            language = null;
            return;
        }
        String code = MultiLangConfig.targetLanguage();
        try {
            // Only the target language, without en_us underneath, so missing keys stay missing.
            ClientLanguage loaded = ClientLanguage.loadFrom(resourceManager, List.of(code), false);
            if (!loaded.has("language.name")) {
                MultiLang.LOGGER.warn("[{}] No translations found for language '{}'", MultiLang.MOD_ID, code);
            }
            language = loaded;
        } catch (RuntimeException e) {
            MultiLang.LOGGER.error("[{}] Failed to load language '{}'", MultiLang.MOD_ID, code, e);
            language = null;
        }
    }

    /** Returns the translation for {@code key}, or {@code null} if the target language lacks it. */
    public static @Nullable String lookup(String key) {
        ClientLanguage current = language;
        return current != null && current.has(key) ? current.getOrDefault(key) : null;
    }
}
