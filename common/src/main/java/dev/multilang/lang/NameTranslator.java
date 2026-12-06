package dev.multilang.lang;

import dev.multilang.config.MultiLangConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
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
        if (stack.isEmpty() || isRenamed(stack)) {
            return null;
        }
        return line(stack.getHoverName());
    }

    /** Second-language line for an entity, or {@code null} if none should be shown. */
    public static @Nullable Component line(Entity entity) {
        if (entity instanceof ItemEntity item) {
            return line(item.getItem());
        }
        // Mobs renamed with a name tag keep only the player's name.
        if (entity.hasCustomName()) {
            return null;
        }
        return line(entity.getName());
    }

    /**
     * Second-language line for an already-chosen display name, or {@code null} if the feature is
     * off, the second language is the game language, a translation is missing, or it's identical.
     */
    public static @Nullable Component line(Component name) {
        if (!MultiLangConfig.enabled()) {
            return null;
        }
        String gameLanguage = Minecraft.getInstance().getLanguageManager().getSelected();
        if (gameLanguage.equalsIgnoreCase(MultiLangConfig.targetLanguage())) {
            return null;
        }
        String translated = TextResolver.resolve(name, SecondaryLanguage::lookup);
        if (translated == null || translated.isBlank() || translated.equals(name.getString())) {
            return null;
        }
        return Component.literal(translated).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
    }

    /** Renamed at an anvil (including renamed name tags). 1.21.1: {@code stack.has(DataComponents.CUSTOM_NAME)}. */
    private static boolean isRenamed(ItemStack stack) {
        return stack.hasCustomHoverName();
    }
}
