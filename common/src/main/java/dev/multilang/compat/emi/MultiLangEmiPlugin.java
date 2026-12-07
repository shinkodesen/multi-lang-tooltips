package dev.multilang.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import dev.multilang.search.SearchTerms;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

/**
 * EMI integration: every item's second-language name becomes an EMI alias, so typing it in EMI's
 * search finds the item. EMI finds this class itself (the "emi" entrypoint on Fabric, the
 * annotation on Forge/NeoForge) and only when EMI is installed. Aliases are read when EMI reloads
 * (joining a world), so a language change applies from the next join.
 */
@EmiEntrypoint
public final class MultiLangEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        for (Item item : BuiltInRegistries.ITEM) {
            String name = SearchTerms.secondLanguageName(item);
            if (name != null) {
                registry.addAlias(EmiStack.of(item), Component.literal(name));
            }
        }
    }
}
