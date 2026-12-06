package dev.multilang.config;

/**
 * Milestone 1: hardcoded settings. A later milestone replaces this with a Cloth Config-backed
 * file plus a Mod Menu / Forge config screen; callers only use these getters, so they won't change.
 */
public final class MultiLangConfig {
    private static boolean enabled = true;
    private static String targetLanguage = "es_es";
    private static boolean jadeIntegration = true;

    private MultiLangConfig() {}

    public static boolean enabled() {
        return enabled;
    }

    /** Add the second-language line to Jade's "what am I looking at" popup (when Jade is installed). */
    public static boolean jadeIntegration() {
        return jadeIntegration;
    }

    /** Minecraft language code, e.g. {@code es_es}, {@code ja_jp}, {@code de_de}. */
    public static String targetLanguage() {
        return targetLanguage;
    }
}
