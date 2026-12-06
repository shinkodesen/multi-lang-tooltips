package dev.multilang;

import com.mojang.logging.LogUtils;
import dev.multilang.config.MultiLangConfig;
import org.slf4j.Logger;

/**
 * Loader-independent entry point. Each loader module calls {@link #init()} from its client
 * initializer, then wires its own events to {@code SecondaryLanguage} and {@code TooltipHandler}.
 */
public final class MultiLang {
    public static final String MOD_ID = "multilang";
    public static final Logger LOGGER = LogUtils.getLogger();

    private MultiLang() {}

    public static void init() {
        LOGGER.info("[{}] Second-language tooltips enabled (target: {})", MOD_ID,
                MultiLangConfig.targetLanguage());
    }
}
