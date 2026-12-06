package dev.multilang.config;

/**
 * Milestone 1: hardcoded settings. A later milestone replaces this with a Cloth Config-backed
 * file plus a Mod Menu / Forge config screen; callers only use these getters, so they won't change.
 */
public final class MultiLangConfig {
    private static boolean enabled = true;
    private static String targetLanguage = "es_es";

    private MultiLangConfig() {}

    public static boolean enabled() {
        return enabled;
    }

    /** Minecraft language code, e.g. {@code es_es}, {@code ja_jp}, {@code de_de}. */
    public static String targetLanguage() {
        return targetLanguage;
    }
}
