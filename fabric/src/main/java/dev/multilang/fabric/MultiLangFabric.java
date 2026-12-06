package dev.multilang.fabric;

import dev.multilang.MultiLang;
import dev.multilang.lang.SecondaryLanguage;
import dev.multilang.toggle.MainLanguageToggle;
import dev.multilang.tooltip.TooltipHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

/** Fabric glue: connects Fabric API events to the loader-independent code in common. */
public final class MultiLangFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MultiLang.init(FabricLoader.getInstance().getConfigDir());

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public ResourceLocation getFabricId() {
                        return ResourceLocation.fromNamespaceAndPath(MultiLang.MOD_ID, "secondary_language");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager resourceManager) {
                        SecondaryLanguage.reload(resourceManager);
                    }
                });

        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> TooltipHandler.onTooltip(stack, lines));

        KeyBindingHelper.registerKeyBinding(MainLanguageToggle.KEY);
        ClientTickEvents.END_CLIENT_TICK.register(client -> MainLanguageToggle.onClientTick());
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) ->
                ScreenKeyboardEvents.afterKeyPress(screen).register((current, key, scancode, modifiers) ->
                        MainLanguageToggle.onScreenKeyPressed(current, key, scancode)));
    }
}
