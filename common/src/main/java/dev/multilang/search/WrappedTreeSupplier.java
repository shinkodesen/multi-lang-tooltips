package dev.multilang.search;

import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A search-tree supplier that wraps the game's own in a {@link SecondLanguageSearchTree}.
 * Used by the SearchRegistry mixin (classes in the mixin package can't be loaded directly).
 */
public interface WrappedTreeSupplier<T> extends SearchRegistry.TreeBuilderSupplier<T> {
    /**
     * The wrapped supplier for the creative-search and recipe-book trees, or {@code null} for any
     * other tree or a supplier that is already wrapped.
     */
    @SuppressWarnings("unchecked")
    static @Nullable WrappedTreeSupplier<?> wrap(SearchRegistry.Key<?> key, SearchRegistry.TreeBuilderSupplier<?> supplier) {
        if (supplier instanceof WrappedTreeSupplier) {
            return null;
        }
        if (key == SearchRegistry.CREATIVE_NAMES) {
            return of((SearchRegistry.TreeBuilderSupplier<ItemStack>) supplier, SearchTerms::of);
        }
        if (key == SearchRegistry.RECIPE_COLLECTIONS) {
            return of((SearchRegistry.TreeBuilderSupplier<RecipeCollection>) supplier, WrappedTreeSupplier::recipeTerms);
        }
        return null;
    }

    private static <T> WrappedTreeSupplier<T> of(SearchRegistry.TreeBuilderSupplier<T> original,
                                                 Function<T, List<String>> terms) {
        return list -> new SecondLanguageSearchTree<>(original.apply(list), list, terms);
    }

    /** A recipe-book entry is found by the items its recipes make. */
    private static List<String> recipeTerms(RecipeCollection collection) {
        List<String> terms = new ArrayList<>();
        for (Recipe<?> recipe : collection.getRecipes()) {
            terms.addAll(SearchTerms.of(recipe.getResultItem(collection.registryAccess())));
        }
        return terms;
    }
}
