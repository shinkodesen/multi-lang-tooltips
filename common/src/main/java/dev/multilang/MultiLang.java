package dev.multilang;

import com.mojang.logging.LogUtils;
import dev.multilang.config.MultiLangConfig;
import org.slf4j.Logger;

import java.nio.file.Path;

/**
 * Loader-independent entry point. Each loader module calls {@link #init(Path)} from its client
 * initializer, then wires its own events to {@code SecondaryLanguage} and {@code TooltipHandler}.
 */
public final class MultiLang {
    public static final String MOD_ID = "multilang";
    public static final Logger LOGGER = LogUtils.getLogger();

    private MultiLang() {}

    /** @param configDir the loader's config folder */
    public static void init(Path configDir) {
        MultiLangConfig.load(configDir);
        LOGGER.info("[{}] Second-language tooltips enabled (target: {})", MOD_ID,
                MultiLangConfig.targetLanguage());
    }
}
