package dev.multilang.tooltip;

import dev.multilang.config.MultiLangConfig;
import dev.multilang.lang.SecondaryLanguage;
import dev.multilang.lang.TextResolver;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Loader-independent tooltip logic; each loader calls this from its tooltip event. */
public final class TooltipHandler {
    private TooltipHandler() {}

    public static void onTooltip(ItemStack stack, List<Component> lines) {
        if (!MultiLangConfig.enabled() || stack.isEmpty() || lines.isEmpty()) {
            return;
        }
        // Renamed at an anvil (including renamed name tags): show the player's name only.
        // 1.21.1 port: replace with stack.has(DataComponents.CUSTOM_NAME).
        if (stack.hasCustomHoverName()) {
            return;
        }
        String gameLanguage = Minecraft.getInstance().getLanguageManager().getSelected();
        if (gameLanguage.equalsIgnoreCase(MultiLangConfig.targetLanguage())) {
            return;
        }

        Component name = stack.getHoverName();
        String translated = TextResolver.resolve(name, SecondaryLanguage::lookup);
        if (translated == null || translated.isBlank() || translated.equals(name.getString())) {
            return;
        }
        // Line 0 is always the item name; put the translation directly beneath it.
        lines.add(1, Component.literal(translated).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
