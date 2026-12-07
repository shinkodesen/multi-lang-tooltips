package dev.multilang.compat.jei;

import dev.multilang.MultiLang;
import dev.multilang.search.SearchTerms;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IIngredientAliasRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * JEI integration: every item's second-language name becomes a JEI alias, so typing it in JEI's
 * search finds the item. JEI finds this class itself (the "jei_mod_plugin" entrypoint on Fabric,
 * the annotation on Forge/NeoForge) and only when JEI is installed. Aliases are read when JEI
 * loads (joining a world), so a language change applies from the next join.
 */
@JeiPlugin
public final class MultiLangJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(MultiLang.MOD_ID, "second_language_names");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerIngredientAliases(IIngredientAliasRegistration registration) {
        for (Item item : BuiltInRegistries.ITEM) {
            String name = SearchTerms.secondLanguageName(item);
            if (name != null) {
                registration.addAlias(item, name);
            }
        }
    }
}
