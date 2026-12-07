package dev.multilang.search;

import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Per-session state for the SessionSearchTrees mixin (classes in the mixin package can't be loaded
 * directly). Remembers which items each search tree was built from, and wraps the trees the game
 * hands out in a {@link SecondLanguageSearchTree}, reusing the wrapper until the game rebuilds the tree.
 */
public final class SessionSearchWrapper {
    /** Key for vanilla's own creative tree; NeoForge also passes per-tab keys. */
    private static final Object CREATIVE = new Object();
    private static final Object RECIPES = new Object();

    private final Map<Object, List<ItemStack>> creativeContents = new ConcurrentHashMap<>();
    private volatile List<RecipeCollection> recipeContents = List.of();
    /** What recipe displays need to resolve their result items (the world the recipes are from). */
    private volatile @Nullable ContextMap recipeContext;
    private final Map<Object, Wrapped<?>> wrapped = new ConcurrentHashMap<>();

    /** Implemented by the mixin on SessionSearchTrees, so loader-specific mixins can reach the wrapper. */
    public interface Holder {
        SessionSearchWrapper multilang$searchWrapper();
    }

    private record Wrapped<T>(SearchTree<T> base, SearchTree<T> tree) {}

    /** The items a creative name tree is being built from ({@code key} null for vanilla's own tree). */
    public void creativeContents(@Nullable Object key, List<ItemStack> items) {
        creativeContents.put(key == null ? CREATIVE : key, items);
    }

    public void recipeContents(List<RecipeCollection> collections, Level level) {
        recipeContext = SlotDisplayContext.fromLevel(level);
        recipeContents = collections;
    }

    public SearchTree<ItemStack> creative(@Nullable Object key, SearchTree<ItemStack> base) {
        Object k = key == null ? CREATIVE : key;
        List<ItemStack> contents = creativeContents.get(k);
        return contents == null ? base : wrap(k, base, contents, SearchTerms::of);
    }

    public SearchTree<RecipeCollection> recipes(SearchTree<RecipeCollection> base) {
        return wrap(RECIPES, base, recipeContents, this::recipeTerms);
    }

    @SuppressWarnings("unchecked")
    private <T> SearchTree<T> wrap(Object key, SearchTree<T> base, List<T> contents, Function<T, List<String>> terms) {
        if (base instanceof SecondLanguageSearchTree) {
            return base; // NeoForge's no-key getter returns the keyed (already wrapped) tree
        }
        Wrapped<?> existing = wrapped.get(key);
        if (existing != null && existing.base() == base) {
            return (SearchTree<T>) existing.tree();
        }
        SearchTree<T> tree = new SecondLanguageSearchTree<>(base, contents, terms);
        wrapped.put(key, new Wrapped<>(base, tree));
        return tree;
    }

    /** A recipe-book entry is found by the items its recipes make. */
    private List<String> recipeTerms(RecipeCollection collection) {
        ContextMap context = recipeContext;
        List<String> terms = new ArrayList<>();
        if (context == null) {
            return terms;
        }
        for (RecipeDisplayEntry entry : collection.getRecipes()) {
            for (ItemStack result : entry.resultItems(context)) {
                terms.addAll(SearchTerms.of(result));
            }
        }
        return terms;
    }
}
