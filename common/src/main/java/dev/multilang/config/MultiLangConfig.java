package dev.multilang.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.multilang.MultiLang;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Settings, stored in {@code config/multilang.json}. Saving and loading needs nothing but
 * Minecraft's bundled Gson, so the mod works without Cloth Config; Cloth only provides the screen.
 */
public final class MultiLangConfig {
    /** Language value meaning "no second language": nothing is loaded and no line is added. */
    public static final String NO_LANGUAGE = "none";
    public static final String DEFAULT_LANGUAGE = NO_LANGUAGE;

    /** The saved form. Public fields so Gson and the config screen can read and write them. */
    public static final class Data {
        public boolean enabled = true;
        public String targetLanguage = DEFAULT_LANGUAGE;
        public ModifierKey enchantmentKey = ModifierKey.SHIFT;
        public boolean enchantmentHint = false;
        public boolean popupIntegration = true;
        /** Show tooltip text only in the second language. Flipped in game with a key (default K). */
        public boolean hideMainLanguage = false;

        public Data copy() {
            Data copy = new Data();
            copy.enabled = enabled;
            copy.targetLanguage = targetLanguage;
            copy.enchantmentKey = enchantmentKey;
            copy.enchantmentHint = enchantmentHint;
            copy.popupIntegration = popupIntegration;
            copy.hideMainLanguage = hideMainLanguage;
            return copy;
        }

        /** Repairs hand-edited or outdated files instead of failing. */
        void validate() {
            targetLanguage = targetLanguage == null || targetLanguage.isBlank()
                    ? DEFAULT_LANGUAGE
                    : targetLanguage.trim().toLowerCase(Locale.ROOT);
            if (enchantmentKey == null) {
                enchantmentKey = ModifierKey.SHIFT;
            }
        }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = MultiLang.MOD_ID + ".json";

    private static volatile Data data = new Data();
    private static @Nullable Path file;

    private MultiLangConfig() {}

    /** Called once by each loader's entrypoint, before the first resource reload. */
    public static void load(Path configDir) {
        file = configDir.resolve(FILE_NAME);
        Data loaded = null;
        if (Files.exists(file)) {
            try {
                loaded = GSON.fromJson(Files.readString(file), Data.class);
            } catch (IOException | JsonParseException e) {
                MultiLang.LOGGER.error("[{}] Could not read {}, using defaults", MultiLang.MOD_ID, file, e);
            }
        }
        Data result = loaded != null ? loaded : new Data();
        result.validate();
        data = result;
        save(); // writes defaults on first run and fills in options added by newer versions
    }

    /** Replaces the settings and saves them. */
    public static void set(Data newData) {
        Data copy = newData.copy();
        copy.validate();
        data = copy;
        save();
    }

    /** A copy of the current settings, for editing. */
    public static Data get() {
        return data.copy();
    }

    private static void save() {
        if (file == null) {
            return;
        }
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(data));
        } catch (IOException e) {
            MultiLang.LOGGER.error("[{}] Could not save {}", MultiLang.MOD_ID, file, e);
        }
    }

    public static boolean enabled() {
        return data.enabled;
    }

    /** Minecraft language code, e.g. {@code es_es}, {@code ja_jp}, {@code de_de}, or {@link #NO_LANGUAGE}. */
    public static String targetLanguage() {
        return data.targetLanguage;
    }

    /** A second language is chosen (the default is none). */
    public static boolean hasTargetLanguage() {
        return !NO_LANGUAGE.equals(data.targetLanguage);
    }

    /** Add the second-language line to the "what am I looking at" popup of Jade or WTHIT (when installed). */
    public static boolean popupIntegration() {
        return data.popupIntegration;
    }

    /** Key that reveals enchantment-name translations in item tooltips. */
    public static ModifierKey enchantmentKey() {
        return data.enchantmentKey;
    }

    /** Show a "Hold Shift for translations" line on enchanted items while the key isn't held. */
    public static boolean enchantmentHint() {
        return data.enchantmentHint;
    }

    /** Tooltips show the second language in place of the game language. */
    public static boolean hideMainLanguage() {
        return data.hideMainLanguage;
    }

    /** Flips {@link #hideMainLanguage()}, saves, and returns the new value. */
    public static boolean toggleHideMainLanguage() {
        Data updated = data.copy();
        updated.hideMainLanguage = !updated.hideMainLanguage;
        set(updated);
        return updated.hideMainLanguage;
    }
}
