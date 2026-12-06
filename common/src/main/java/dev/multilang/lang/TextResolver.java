package dev.multilang.lang;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns a {@link Component} into plain text using a translation table other than the game's.
 * Vanilla's {@link TranslatableContents} always resolves against the global language, so
 * translatable nodes are formatted here instead; everything else (literal text, etc.) passes through.
 */
public final class TextResolver {
    /** Same placeholder syntax vanilla accepts: {@code %s}, {@code %1$s}, {@code %%}. */
    private static final Pattern FORMAT = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    private TextResolver() {}

    /**
     * @param lookup returns the translation for a key, or {@code null} when missing
     * @return the resolved text, or {@code null} if any key in the tree is missing or malformed
     */
    public static @Nullable String resolve(Component component, Function<String, @Nullable String> lookup) {
        StringBuilder out = new StringBuilder();
        return append(component, lookup, out) ? out.toString() : null;
    }

    private static boolean append(Component component, Function<String, @Nullable String> lookup, StringBuilder out) {
        ComponentContents contents = component.getContents();
        if (contents instanceof TranslatableContents translatable) {
            if (!appendTranslatable(translatable, lookup, out)) {
                return false;
            }
        } else {
            contents.visit(text -> {
                out.append(text);
                return Optional.empty();
            });
        }
        for (Component sibling : component.getSiblings()) {
            if (!append(sibling, lookup, out)) {
                return false;
            }
        }
        return true;
    }

    private static boolean appendTranslatable(TranslatableContents contents, Function<String, @Nullable String> lookup,
                                              StringBuilder out) {
        String pattern = lookup.apply(contents.getKey());
        if (pattern == null) {
            return false;
        }
        Object[] args = contents.getArgs();
        Matcher matcher = FORMAT.matcher(pattern);
        int position = 0;
        int implicitIndex = 0;
        while (matcher.find()) {
            out.append(pattern, position, matcher.start());
            String type = matcher.group(2);
            if ("%".equals(type)) {
                out.append('%');
            } else if ("s".equals(type)) {
                String explicit = matcher.group(1);
                int index = explicit != null ? Integer.parseInt(explicit) - 1 : implicitIndex++;
                if (index < 0 || index >= args.length || !appendArg(args[index], lookup, out)) {
                    return false;
                }
            } else {
                return false; // vanilla rejects other specifiers too
            }
            position = matcher.end();
        }
        out.append(pattern, position, pattern.length());
        return true;
    }

    private static boolean appendArg(@Nullable Object arg, Function<String, @Nullable String> lookup, StringBuilder out) {
        if (arg instanceof Component component) {
            return append(component, lookup, out);
        }
        out.append(arg);
        return true;
    }
}
