package dev.multilang.fabric;

import dev.multilang.MultiLang;
import dev.multilang.lang.SecondaryLanguage;
import dev.multilang.toggle.MainLanguageToggle;
import dev.multilang.tooltip.TooltipHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

/** Fabric glue: connects Fabric API events to the loader-independent code in common. */
public final class MultiLangFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MultiLang.init(FabricLoader.getInstance().getConfigDir());

        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                Identifier.fromNamespaceAndPath(MultiLang.MOD_ID, "secondary_language"),
                (ResourceManagerReloadListener) SecondaryLanguage::reload);

        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> TooltipHandler.onTooltip(stack, lines));

        KeyMapping.Category.register(MainLanguageToggle.CATEGORY.id());
        KeyMappingHelper.registerKeyMapping(MainLanguageToggle.KEY);
        ClientTickEvents.END_CLIENT_TICK.register(client -> MainLanguageToggle.onClientTick());
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
                ScreenKeyboardEvents.afterKeyPress(screen).register(MainLanguageToggle::onScreenKeyPressed));
    }
}
