package dev.multilang.config.screen;

import dev.multilang.config.ModifierKey;
import dev.multilang.config.MultiLangConfig;
import dev.multilang.lang.SecondaryLanguage;
import dev.multilang.search.SearchTerms;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.DropdownMenuBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The settings screen, built with Cloth Config. Only loaded when Cloth Config is installed
 * (each loader checks before opening it), and shared by every loader.
 */
public final class MultiLangConfigScreen {
    private static final String KEY = "multilang.config.";

    private MultiLangConfigScreen() {}

    public static Screen create(@Nullable Screen parent) {
        MultiLangConfig.Data defaults = new MultiLangConfig.Data();
        MultiLangConfig.Data edited = MultiLangConfig.get();
        String languageBefore = edited.targetLanguage;

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable(KEY + "title"));
        ConfigEntryBuilder entries = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Component.translatable(KEY + "category.general"));
        List<AbstractConfigListEntry<?>> settings = new ArrayList<>();

        settings.add(entries.startBooleanToggle(Component.translatable(KEY + "enabled"), edited.enabled)
                .setDefaultValue(defaults.enabled)
                .setSaveConsumer(value -> edited.enabled = value)
                .build());

        settings.add(entries.startBooleanToggle(Component.translatable(KEY + "hide_main_language"),
                        edited.hideMainLanguage)
                .setDefaultValue(defaults.hideMainLanguage)
                .setSaveConsumer(value -> edited.hideMainLanguage = value)
                .build());

        settings.add(languageDropdown(edited.targetLanguage, defaults.targetLanguage,
                value -> edited.targetLanguage = value));

        settings.add(entries.startEnumSelector(Component.translatable(KEY + "enchantment_key"),
                        ModifierKey.class, edited.enchantmentKey)
                .setDefaultValue(defaults.enchantmentKey)
                .setEnumNameProvider(key -> Component.translatable(
                        KEY + "modifier_key." + key.name().toLowerCase(Locale.ROOT)))
                .setSaveConsumer(value -> edited.enchantmentKey = value)
                .build());

        settings.add(entries.startBooleanToggle(Component.translatable(KEY + "enchantment_hint"),
                        edited.enchantmentHint)
                .setDefaultValue(defaults.enchantmentHint)
                .setTooltip(Component.translatable(KEY + "enchantment_hint.tooltip"))
                .setSaveConsumer(value -> edited.enchantmentHint = value)
                .build());

        settings.add(entries.startBooleanToggle(Component.translatable(KEY + "popup_integration"),
                        edited.popupIntegration)
                .setDefaultValue(defaults.popupIntegration)
                .setTooltip(Component.translatable(KEY + "popup_integration.tooltip"))
                .setSaveConsumer(value -> edited.popupIntegration = value)
                .build());

        settings.forEach(general::addEntry);
        general.addEntry(new ResetAllEntry(Component.translatable(KEY + "reset_all"), settings));

        builder.setSavingRunnable(() -> {
            MultiLangConfig.set(edited);
            if (!MultiLangConfig.targetLanguage().equals(languageBefore)) {
                SecondaryLanguage.reload(Minecraft.getInstance().getResourceManager());
            }
            SearchTerms.invalidate();
        });
        return builder.build();
    }

    /**
     * "None" followed by a searchable list of every language the game offers, shown as
     * "Español (España)  es_es".
     */
    private static LanguageDropdownEntry languageDropdown(String current, String defaultValue,
                                                          Consumer<String> saveConsumer) {
        Map<String, LanguageInfo> languages = Minecraft.getInstance().getLanguageManager().getLanguages();
        List<String> codes = new ArrayList<>();
        codes.add(MultiLangConfig.NO_LANGUAGE);
        languages.keySet().stream()
                .sorted(Comparator.comparing(code -> label(languages, code).getString(), String.CASE_INSENSITIVE_ORDER))
                .forEach(codes::add);

        LanguageDropdownEntry entry = new LanguageDropdownEntry(Component.translatable(KEY + "target_language"),
                () -> defaultValue, saveConsumer, codes,
                DropdownMenuBuilder.TopCellElementBuilder.of(current,
                        typed -> parseLanguage(languages, typed),
                        code -> label(languages, code)),
                DropdownMenuBuilder.CellCreatorBuilder.of(code -> label(languages, code)));
        entry.setSuggestionMode(false);
        entry.setErrorSupplier(() -> {
            String code = entry.getValue();
            return MultiLangConfig.NO_LANGUAGE.equals(code) || languages.containsKey(code)
                    ? Optional.empty()
                    : Optional.of(Component.translatable(KEY + "target_language.unknown"));
        });
        return entry;
    }

    private static Component label(Map<String, LanguageInfo> languages, String code) {
        if (MultiLangConfig.NO_LANGUAGE.equals(code)) {
            return Component.translatable(KEY + "target_language.none");
        }
        LanguageInfo info = languages.get(code);
        return info == null
                ? Component.literal(code)
                : Component.literal(info.toComponent().getString() + "  " + code);
    }

    /** Accepts a language code ("ja_jp"), "none", or the label shown in the list. */
    private static @Nullable String parseLanguage(Map<String, LanguageInfo> languages, String typed) {
        String text = typed.trim();
        String code = text.toLowerCase(Locale.ROOT);
        if (languages.containsKey(code)) {
            return code;
        }
        if (code.equals(MultiLangConfig.NO_LANGUAGE)
                || text.equalsIgnoreCase(label(languages, MultiLangConfig.NO_LANGUAGE).getString())) {
            return MultiLangConfig.NO_LANGUAGE;
        }
        return languages.keySet().stream()
                .filter(candidate -> label(languages, candidate).getString().equalsIgnoreCase(text))
                .findFirst()
                .orElse(null);
    }
}
