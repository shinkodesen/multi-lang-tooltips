package dev.multilang.config.screen;

import com.google.common.collect.ImmutableList;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.List;
import java.util.Optional;

/**
 * A "Reset all" button row. It presses every other entry's own Reset button, so the defaults show
 * on screen and are kept only when the user clicks Save (Cancel still discards them).
 */
final class ResetAllEntry extends AbstractConfigListEntry<Boolean> {
    private static final String CLOTH_RESET_KEY = "text.cloth-config.reset_value";
    private static final int BUTTON_WIDTH = 150;

    private final Button button;

    ResetAllEntry(Component label, List<? extends AbstractConfigListEntry<?>> entries) {
        super(label, false);
        this.button = Button.builder(label, pressed -> entries.forEach(ResetAllEntry::reset))
                .bounds(0, 0, BUTTON_WIDTH, 20)
                .build();
    }

    private static void reset(AbstractConfigListEntry<?> entry) {
        for (GuiEventListener child : entry.children()) {
            if (child instanceof Button reset
                    && reset.getMessage().getContents() instanceof TranslatableContents key
                    && CLOTH_RESET_KEY.equals(key.getKey())) {
                // Any input will do: Cloth's reset buttons ignore which key or click pressed them.
                reset.onPress(new KeyEvent(0, 0, 0));
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth,
                                   int entryHeight, int mouseX, int mouseY, boolean isHovered, float delta) {
        super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
        button.setX(x + (entryWidth - BUTTON_WIDTH) / 2);
        button.setY(y);
        button.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public Boolean getValue() {
        return false;
    }

    @Override
    public Optional<Boolean> getDefaultValue() {
        return Optional.empty();
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return ImmutableList.of(button);
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return ImmutableList.of(button);
    }
}
