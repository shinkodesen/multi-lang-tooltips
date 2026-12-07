package dev.multilang.search;

import dev.multilang.config.MultiLangConfig;
import dev.multilang.lang.NameTranslator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The words an item can be found by in a search box: its name in the game language and in the
 * second language, plus the names of its enchantments (so enchanted books can be found by
 * enchantment). Shared by the vanilla search boxes and the recipe viewer integrations.
 */
public final class SearchTerms {
    /** Bumped whenever the second language or the settings change, so caches know to rebuild. */
    private static volatile int generation;
    private static volatile @Nullable Map<String, Set<String>> secondNamesByName;
    private static volatile int secondNamesGeneration = -1;

    private SearchTerms() {}

    /** Call after the second language reloads or the settings change. */
    public static void invalidate() {
        generation++;
    }

    public static int generation() {
        return generation;
    }

    /** Whether there's anything to add: the mod is on and a second language is chosen. */
    public static boolean active() {
        return MultiLangConfig.enabled() && MultiLangConfig.hasTargetLanguage();
    }

    /** Lowercase search terms for {@code stack} in both languages; empty when {@link #active()} is false. */
    public static List<String> of(ItemStack stack) {
        List<String> terms = new ArrayList<>();
        if (!active() || stack.isEmpty()) {
            return terms;
        }
        add(terms, stack.getHoverName().getString());
        add(terms, NameTranslator.translate(stack));
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        for (var entry : enchantments.entrySet()) {
            Component name = Enchantment.getFullname(entry.getKey(), entry.getIntValue());
            add(terms, name.getString());
            add(terms, NameTranslator.translate(name));
        }
        return terms;
    }

    /** The second-language name of an item, or {@code null} if there is none to add. */
    public static @Nullable String secondLanguageName(Item item) {
        return active() ? NameTranslator.translate(item.getDefaultInstance()) : null;
    }

    /**
     * Second-language names (lowercase) of every item whose game-language name is {@code name}
     * (any case). For search boxes that only hand over the displayed text, like REI's.
     */
    public static Set<String> secondLanguageNamesFor(String name) {
        if (!active()) {
            return Set.of();
        }
        Map<String, Set<String>> map = secondNamesByName;
        if (map == null || secondNamesGeneration != generation) {
            map = buildSecondNames();
        }
        return map.getOrDefault(lower(name), Set.of());
    }

    /** Called from search threads too (REI), so one thread builds while the others wait. */
    private static synchronized Map<String, Set<String>> buildSecondNames() {
        int building = generation;
        Map<String, Set<String>> existing = secondNamesByName;
        if (existing != null && secondNamesGeneration == building) {
            return existing; // another thread just built it
        }
        Map<String, Set<String>> map = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            String second = secondLanguageName(item);
            if (second != null) {
                map.computeIfAbsent(lower(item.getDefaultInstance().getHoverName().getString()),
                        key -> new LinkedHashSet<>()).add(lower(second));
            }
        }
        secondNamesByName = map;
        secondNamesGeneration = building;
        return map;
    }

    public static String lower(String text) {
        return text.toLowerCase(Locale.ROOT);
    }

    private static void add(List<String> terms, @Nullable String term) {
        if (term != null && !term.isBlank()) {
            terms.add(lower(term));
        }
    }
}
