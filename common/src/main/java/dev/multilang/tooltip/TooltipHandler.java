package dev.multilang.tooltip;

import dev.multilang.lang.NameTranslator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Loader-independent inventory tooltip logic; each loader calls this from its tooltip event. */
public final class TooltipHandler {
    private TooltipHandler() {}

    public static void onTooltip(ItemStack stack, List<Component> lines) {
        if (lines.isEmpty()) {
            return;
        }
        Component line = NameTranslator.line(stack);
        if (line != null) {
            // Line 0 is always the item name; put the translation directly beneath it.
            lines.add(1, line);
        }
    }
}
