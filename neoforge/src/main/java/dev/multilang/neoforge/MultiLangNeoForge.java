package dev.multilang.neoforge;

import dev.multilang.MultiLang;
import dev.multilang.config.screen.MultiLangConfigScreen;
import dev.multilang.lang.SecondaryLanguage;
import dev.multilang.toggle.MainLanguageToggle;
import dev.multilang.tooltip.TooltipHandler;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * NeoForge entrypoint: connects NeoForge events to the loader-independent code in common.
 * {@code dist = CLIENT} means NeoForge never loads this class on a dedicated server.
 */
@Mod(value = MultiLang.MOD_ID, dist = Dist.CLIENT)
public final class MultiLangNeoForge {
    /** Cloth Config's mod id on NeoForge. */
    private static final String CLOTH_CONFIG = "cloth_config";

    public MultiLangNeoForge(IEventBus modBus, ModContainer container) {
        MultiLang.init(FMLPaths.CONFIGDIR.get());

        modBus.addListener((AddClientReloadListenersEvent event) ->
                event.addListener(Identifier.fromNamespaceAndPath(MultiLang.MOD_ID, "secondary_language"),
                        (ResourceManagerReloadListener) SecondaryLanguage::reload));

        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
                TooltipHandler.onTooltip(event.getItemStack(), event.getToolTip()));

        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.registerCategory(MainLanguageToggle.CATEGORY);
            event.register(MainLanguageToggle.KEY);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> MainLanguageToggle.onClientTick());
        NeoForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post event) ->
                MainLanguageToggle.onScreenKeyPressed(event.getScreen(), event.getKeyEvent()));

        // "Config" button in NeoForge's mod list. The screen is drawn by Cloth Config, so only offer it then.
        if (ModList.get().isLoaded(CLOTH_CONFIG)) {
            container.registerExtensionPoint(IConfigScreenFactory.class,
                    (IConfigScreenFactory) (mod, parent) -> MultiLangConfigScreen.create(parent));
        }
    }
}
