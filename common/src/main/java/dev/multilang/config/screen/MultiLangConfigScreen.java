package dev.multilang.config.screen;

import dev.multilang.config.ModifierKey;
import dev.multilang.config.MultiLangConfig;
import dev.multilang.lang.SecondaryLanguage;
import dev.multilang.search.SearchTerms;
import dev.multilang.toggle.MainLanguageToggle;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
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

        // The same key as in Controls (named as it is there); changing it here changes it there too.
        settings.add(entries.startKeyCodeField(Component.translatable(MainLanguageToggle.KEY.getName()),
                        MainLanguageToggle.boundKey())
                .setDefaultValue(MainLanguageToggle.KEY.getDefaultKey())
                .setAllowModifiers(false)
                .setKeySaveConsumer(MainLanguageToggle::setKey)
                .build());

        settings.add(languagePicker(edited.targetLanguage, defaults.targetLanguage,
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

    /** A button showing the chosen language; it opens a searchable list like the game's language screen. */
    private static LanguagePickerEntry languagePicker(String current, String defaultValue,
                                                      Consumer<String> saveConsumer) {
        Map<String, LanguageInfo> languages = Minecraft.getInstance().getLanguageManager().getLanguages();
        LanguagePickerEntry entry = new LanguagePickerEntry(Component.translatable(KEY + "target_language"),
                current, () -> defaultValue, code -> label(languages, code), saveConsumer);
        entry.setErrorSupplier(() -> {
            String code = entry.getValue();
            return MultiLangConfig.NO_LANGUAGE.equals(code) || languages.containsKey(code)
                    ? Optional.empty()
                    : Optional.of(Component.translatable(KEY + "target_language.unknown"));
        });
        return entry;
    }

    /** "None", the language as the game's language screen shows it, or the bare code if it's unknown. */
    private static Component label(Map<String, LanguageInfo> languages, String code) {
        if (MultiLangConfig.NO_LANGUAGE.equals(code)) {
            return Component.translatable(KEY + "target_language.none");
        }
        LanguageInfo info = languages.get(code);
        return info == null ? Component.literal(code) : info.toComponent();
    }
}
