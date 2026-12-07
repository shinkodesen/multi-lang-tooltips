package dev.multilang.neoforge.compat;

import dev.multilang.compat.rei.MultiLangReiPlugin;
import me.shedaniel.rei.forge.REIPluginClient;

/** REI on NeoForge finds client plugins by this annotation; the plugin itself lives in common. */
@REIPluginClient
public final class MultiLangReiNeoForgePlugin extends MultiLangReiPlugin {
}
