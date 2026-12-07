package dev.multilang.search;

import net.minecraft.client.searchtree.RefreshableSearchTree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * Wraps a vanilla search tree (creative search, recipe book) so it also finds entries by their
 * {@link SearchTerms} in both languages. Results keep the vanilla order. Searches containing
 * {@code :} are id searches and go to the vanilla tree alone.
 */
public final class SecondLanguageSearchTree<T> implements RefreshableSearchTree<T> {
    private final RefreshableSearchTree<T> base;
    private final List<T> contents;
    private final Function<T, List<String>> terms;

    /** Terms per entry, in content order; rebuilt lazily when {@link SearchTerms#generation()} changes. */
    private List<List<String>> index = List.of();
    private int indexGeneration = -1;

    public SecondLanguageSearchTree(RefreshableSearchTree<T> base, List<T> contents, Function<T, List<String>> terms) {
        this.base = base;
        this.contents = contents;
        this.terms = terms;
    }

    @Override
    public void refresh() {
        base.refresh();
        indexGeneration = -1;
    }

    @Override
    public List<T> search(String query) {
        List<T> found = base.search(query);
        String needle = SearchTerms.lower(query.trim());
        if (needle.isEmpty() || needle.indexOf(':') >= 0 || !SearchTerms.active()) {
            return found;
        }
        List<List<String>> current = index();
        Set<T> inBase = Collections.newSetFromMap(new IdentityHashMap<>());
        inBase.addAll(found);
        List<T> result = new ArrayList<>(found.size());
        boolean added = false;
        for (int i = 0; i < contents.size(); i++) {
            T entry = contents.get(i);
            if (inBase.contains(entry)) {
                result.add(entry);
            } else if (matches(current.get(i), needle)) {
                result.add(entry);
                added = true;
            }
        }
        return added ? result : found;
    }

    private List<List<String>> index() {
        int generation = SearchTerms.generation();
        if (indexGeneration != generation || index.size() != contents.size()) {
            List<List<String>> built = new ArrayList<>(contents.size());
            for (T entry : contents) {
                built.add(terms.apply(entry));
            }
            index = built;
            indexGeneration = generation;
        }
        return index;
    }

    private static boolean matches(List<String> entryTerms, String needle) {
        for (String term : entryTerms) {
            if (term.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
