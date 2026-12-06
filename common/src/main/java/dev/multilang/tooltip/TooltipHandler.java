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
        if (lines.isEmpty()) {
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
     * While the configured key is held, appends the second-language name to each enchantment line:
     * {@code Sharpness V  ·  Filo V}. Works for enchanted items and enchanted books alike.
     */
    private static void addEnchantmentTranslations(ItemStack stack, List<Component> lines) {
        ModifierKey key = MultiLangConfig.enchantmentKey();
        if (!MultiLangConfig.enabled() || key == ModifierKey.NEVER) {
            return;
        }
        // Stored enchantments for enchanted books, applied ones for everything else.
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        if (enchantments.isEmpty()) {
            return;
        }
        // Enchantment lines start with the enchantment's description (then " " + level), so match
        // on its translation key. Enchantments hidden from the tooltip simply aren't in the list.
        Set<String> enchantmentKeys = enchantments.keySet().stream()
                .map(enchantment -> translationKey(enchantment.value().description()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<Integer> enchantmentLines = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            if (enchantmentKeys.contains(translationKey(lines.get(i)))) {
                enchantmentLines.add(i);
            }
        }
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

    private static @Nullable String translationKey(Component component) {
        return component.getContents() instanceof TranslatableContents translatable ? translatable.getKey() : null;
    }
}
