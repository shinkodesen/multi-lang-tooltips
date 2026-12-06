package dev.multilang.lang;

import dev.multilang.config.MultiLangConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The single place that decides whether and how a name is shown in the second language.
 * Inventory tooltips and every "what am I looking at" integration go through here, so they agree.
 */
public final class NameTranslator {
    private NameTranslator() {}

    /** Second-language line for an item, or {@code null} if none should be shown. */
    public static @Nullable Component line(ItemStack stack) {
        String translated = translate(stack);
        return translated == null ? null : style(Component.literal(translated));
    }

    /** Plain second-language name of an item, or {@code null} if none should be shown (e.g. renamed). */
    public static @Nullable String translate(ItemStack stack) {
        if (stack.isEmpty() || isRenamed(stack)) {
            return null;
        }
        return translate(stack.getHoverName());
    }

    /** Second-language line for an entity, or {@code null} if none should be shown. */
    public static @Nullable Component line(Entity entity) {
        String translated = translate(entity);
        return translated == null ? null : style(Component.literal(translated));
    }

    /** Plain second-language name of an entity, or {@code null} if none should be shown (e.g. name-tagged). */
    public static @Nullable String translate(Entity entity) {
        if (entity instanceof ItemEntity item) {
            return translate(item.getItem());
        }
        // Mobs renamed with a name tag keep only the player's name.
        if (entity.hasCustomName()) {
            return null;
        }
        return translate(entity.getName());
    }

    /**
     * Second-language line for an already-chosen display name, or {@code null} if the feature is
     * off, the second language is the game language, a translation is missing, or it's identical.
     */
    public static @Nullable Component line(Component name) {
        String translated = translate(name);
        return translated == null ? null : style(Component.literal(translated));
    }

    /**
     * Plain second-language text for any displayed text, or {@code null} under the same conditions
     * as {@link #line(Component)}.
     */
    public static @Nullable String translate(Component text) {
        if (!MultiLangConfig.enabled() || !MultiLangConfig.hasTargetLanguage()) {
            return null;
        }
        String gameLanguage = Minecraft.getInstance().getLanguageManager().getSelected();
        if (gameLanguage.equalsIgnoreCase(MultiLangConfig.targetLanguage())) {
            return null;
        }
        String translated = TextResolver.resolve(text, SecondaryLanguage::lookup);
        if (translated == null || translated.isBlank() || translated.equals(text.getString())) {
            return null;
        }
        return translated;
    }

    /** The look shared by every second-language text this mod adds. */
    public static MutableComponent style(MutableComponent text) {
        return text.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
    }

    /** Renamed at an anvil (including renamed name tags). On 1.20.1 this is {@code hasCustomHoverName()}. */
    private static boolean isRenamed(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_NAME);
    }
}
