package dev.multilang.compat.rei;

import dev.multilang.search.SearchTerms;
import me.shedaniel.rei.api.client.search.method.InputMethod;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Matches like REI's default input method, and also matches an item whose second-language name
 * contains the search text. REI only hands over the displayed (game-language) text, so the
 * translation is looked up from it. REI searches on several threads; {@link SearchTerms} is safe for that.
 */
enum SecondLanguageInputMethod implements InputMethod<String> {
    INSTANCE;

    /** Offered for every game language, but only once a second language is chosen. */
    @Override
    public List<Locale> getMatchingLocales() {
        return SearchTerms.active() ? InputMethod.getAllLocales() : List.of();
    }

    @Override
    public Iterable<String> expendFilter(String filter) {
        return List.of(SearchTerms.lower(filter));
    }

    @Override
    public boolean contains(String text, String filter) {
        if (SearchTerms.lower(text).contains(filter)) {
            return true;
        }
        for (String second : SearchTerms.secondLanguageNamesFor(text)) {
            if (second.contains(filter)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public CompletableFuture<Void> prepare(Executor executor) {
        // Build the name table up front instead of on the first keystroke.
        return CompletableFuture.runAsync(() -> SearchTerms.secondLanguageNamesFor(""), executor);
    }

    @Override
    public CompletableFuture<Void> dispose(Executor executor) {
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public Component getName() {
        return Component.translatable("multilang.rei.input_method");
    }

    @Override
    public Component getDescription() {
        return Component.translatable("multilang.rei.input_method.description");
    }
}
