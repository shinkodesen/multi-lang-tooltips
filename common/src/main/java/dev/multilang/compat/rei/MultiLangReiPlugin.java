package dev.multilang.compat.rei;

import dev.multilang.MultiLang;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.search.method.InputMethodRegistry;
import net.minecraft.resources.ResourceLocation;

/**
 * REI integration: adds a "Second language" input method that also matches item names in the
 * second language. Players pick it from the input-method menu next to REI's search field.
 * Found through the "rei_client" entrypoint on Fabric and an annotated subclass on Forge/NeoForge.
 */
public class MultiLangReiPlugin implements REIClientPlugin {
    @Override
    public void registerInputMethods(InputMethodRegistry registry) {
        registry.add(ResourceLocation.fromNamespaceAndPath(MultiLang.MOD_ID, "second_language"), SecondLanguageInputMethod.INSTANCE);
    }
}
