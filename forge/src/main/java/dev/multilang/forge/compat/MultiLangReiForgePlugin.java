package dev.multilang.forge.compat;

import dev.multilang.compat.rei.MultiLangReiPlugin;
import me.shedaniel.rei.forge.REIPluginClient;

/** REI on Forge finds client plugins by this annotation; the plugin itself lives in common. */
@REIPluginClient
public final class MultiLangReiForgePlugin extends MultiLangReiPlugin {
}
