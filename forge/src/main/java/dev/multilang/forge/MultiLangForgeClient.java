package dev.multilang.forge;

import dev.multilang.MultiLang;
import dev.multilang.config.screen.MultiLangConfigScreen;
import dev.multilang.lang.SecondaryLanguage;
import dev.multilang.toggle.MainLanguageToggle;
import dev.multilang.tooltip.TooltipHandler;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge glue: connects Forge events to the loader-independent code in common. */
final class MultiLangForgeClient {
    /** Cloth Config's mod id on Forge. */
    private static final String CLOTH_CONFIG = "cloth_config";

    private MultiLangForgeClient() {}

    @SuppressWarnings("removal") // ModLoadingContext.get(): see MultiLangForge
    static void init(IEventBus modBus) {
        MultiLang.init(FMLPaths.CONFIGDIR.get());

        modBus.addListener((RegisterClientReloadListenersEvent event) ->
                event.registerReloadListener((ResourceManagerReloadListener) SecondaryLanguage::reload));

        MinecraftForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
                TooltipHandler.onTooltip(event.getItemStack(), event.getToolTip()));

        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(MainLanguageToggle.KEY));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                MainLanguageToggle.onClientTick();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post event) ->
                MainLanguageToggle.onScreenKeyPressed(event.getScreen(), event.getKeyCode(), event.getScanCode()));

        // "Config" button in Forge's mod list. The screen is drawn by Cloth Config, so only offer it then.
        if (ModList.get().isLoaded(CLOTH_CONFIG)) {
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory(
                            (minecraft, parent) -> MultiLangConfigScreen.create(parent)));
        }
    }
}
