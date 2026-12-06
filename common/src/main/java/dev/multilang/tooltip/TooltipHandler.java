package dev.multilang.tooltip;

import dev.multilang.config.ModifierKey;
import dev.multilang.config.MultiLangConfig;
import dev.multilang.lang.NameTranslator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Loader-independent inventory tooltip logic; each loader calls this from its tooltip event. */
public final class TooltipHandler {
    private static final String SUFFIX_SEPARATOR = "  ·  ";

    private TooltipHandler() {}

    public static void onTooltip(ItemStack stack, List<Component> lines) {
        if (lines.isEmpty() || !MultiLangConfig.enabled()) {
            return;
        }
        if (MultiLangConfig.hideMainLanguage()) {
            showSecondLanguageOnly(stack, lines);
            return;
        }
        addEnchantmentTranslations(stack, lines);

        Component line = NameTranslator.line(stack);
        if (line != null) {
            // Line 0 is always the item name; put the translation directly beneath it.
            lines.add(1, line);
        }
    }

    /**
     * "Second language only" mode: the name and enchantment lines are replaced by their translation,
     * keeping their color (rarity, curses). Lines without a translation, and renamed items, stay as they are.
     */
    private static void showSecondLanguageOnly(ItemStack stack, List<Component> lines) {
        String name = NameTranslator.translate(stack);
        if (name != null) {
            lines.set(0, Component.literal(name).withStyle(lines.get(0).getStyle()));
        }
        for (int index : enchantmentLines(stack, lines)) {
            Component line = lines.get(index);
            String translated = NameTranslator.translate(line);
            if (translated != null) {
                lines.set(index, Component.literal(translated).withStyle(line.getStyle()));
            }
        }
    }

    /**
     * While the configured key is held, appends the second-language name to each enchantment line:
     * {@code Sharpness V  ·  Filo V}. Works for enchanted items and enchanted books alike.
     */
    private static void addEnchantmentTranslations(ItemStack stack, List<Component> lines) {
        ModifierKey key = MultiLangConfig.enchantmentKey();
        if (key == ModifierKey.NEVER) {
            return;
        }
        List<Integer> enchantmentLines = enchantmentLines(stack, lines);
        if (enchantmentLines.isEmpty()) {
            return;
        }

        if (!key.isActive()) {
            String hintKey = key.hintKey();
            if (MultiLangConfig.enchantmentHint() && hintKey != null) {
                lines.add(Component.translatable(hintKey).withStyle(ChatFormatting.DARK_GRAY));
            }
            return;
        }
        for (int index : enchantmentLines) {
            Component line = lines.get(index);
            String translated = NameTranslator.translate(line);
            if (translated != null) {
                lines.set(index, line.copy().append(
                        NameTranslator.style(Component.literal(SUFFIX_SEPARATOR + translated))));
            }
        }
    }

    /**
     * Indices of the tooltip lines that name one of the stack's enchantments (stored ones for
     * enchanted books, applied ones for everything else). Those lines start with the enchantment's
     * description (then " " + level), so match on its translation key. Enchantments hidden from the
     * tooltip simply aren't in the list.
     */
    private static List<Integer> enchantmentLines(ItemStack stack, List<Component> lines) {
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        List<Integer> result = new ArrayList<>();
        if (enchantments.isEmpty()) {
            return result;
        }
        Set<String> enchantmentKeys = enchantments.keySet().stream()
                .map(enchantment -> translationKey(enchantment.value().description()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        for (int i = 1; i < lines.size(); i++) {
            if (enchantmentKeys.contains(translationKey(lines.get(i)))) {
                result.add(i);
            }
        }
        return result;
    }

    private static @Nullable String translationKey(Component component) {
        return component.getContents() instanceof TranslatableContents translatable ? translatable.getKey() : null;
    }
}
