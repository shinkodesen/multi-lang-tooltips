package dev.multilang.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.multilang.config.screen.MultiLangConfigScreen;
import net.fabricmc.loader.api.FabricLoader;

/** Mod Menu's "Configure" button. Only offered when Cloth Config, which draws the screen, is installed. */
public final class MultiLangModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            return parent -> null; // Mod Menu then shows no config button
        }
        return MultiLangConfigScreen::create;
    }
}
