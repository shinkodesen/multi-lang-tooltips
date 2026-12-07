package dev.multilang.config.screen;

import me.shedaniel.clothconfig2.gui.entries.DropdownBoxEntry;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Cloth's dropdown, except the list closes once a language is picked. Cloth keeps it open until
 * something else is clicked, because picking a cell doesn't take focus away from the entry.
 */
final class LanguageDropdownEntry extends DropdownBoxEntry<String> {
    @SuppressWarnings({"deprecation", "UnstableApiUsage"})
    LanguageDropdownEntry(Component fieldName, Supplier<String> defaultValue, Consumer<String> saveConsumer,
                          Iterable<String> selections, SelectionTopCellElement<String> topCell,
                          SelectionCellCreator<String> cellCreator) {
        super(fieldName, Component.translatable("text.cloth-config.reset_value"), null, false, defaultValue,
                saveConsumer, selections, topCell, cellCreator);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean handled = super.mouseClicked(event, doubleClick);
        // A picked cell clears the selection element's focus; clear ours too so the list collapses.
        if (handled && getFocused() == selectionElement && selectionElement.getFocused() == null) {
            setFocused(null);
        }
        return handled;
    }
}
