package dev.multilang.config.screen;

import com.google.common.collect.ImmutableList;
import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The "Second language" row: a button showing the chosen language that opens
 * {@link LanguagePickerScreen}, plus Cloth's usual Reset button. Laid out like Cloth's own rows.
 */
final class LanguagePickerEntry extends TooltipListEntry<String> {
    /** Cloth's Reset label; {@link ResetAllEntry} finds the Reset button by it. */
    private static final String CLOTH_RESET_KEY = "text.cloth-config.reset_value";
    private static final int CONTROLS_WIDTH = 150;

    private final String original;
    private final Supplier<String> defaultValue;
    private final Function<String, Component> label;
    private final Button pickButton;
    private final Button resetButton;
    private final List<Button> widgets;
    private String value;

    @SuppressWarnings({"deprecation", "UnstableApiUsage"})
    LanguagePickerEntry(Component fieldName, String value, Supplier<String> defaultValue,
                        Function<String, Component> label, Consumer<String> saveConsumer) {
        super(fieldName, Optional::empty);
        this.original = value;
        this.value = value;
        this.defaultValue = defaultValue;
        this.label = label;
        this.saveCallback = saveConsumer;
        Font font = Minecraft.getInstance().font;
        this.pickButton = Button.builder(Component.empty(), button -> openPicker())
                .bounds(0, 0, CONTROLS_WIDTH, 20)
                .build();
        Component resetLabel = Component.translatable(CLOTH_RESET_KEY);
        this.resetButton = Button.builder(resetLabel, button -> this.value = defaultValue.get())
                .bounds(0, 0, font.width(resetLabel) + 6, 20)
                .build();
        this.widgets = ImmutableList.of(pickButton, resetButton);
    }

    private void openPicker() {
        Minecraft.getInstance().gui.setScreen(new LanguagePickerScreen(getConfigScreen(), getFieldName(), value,
                label, picked -> value = picked));
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public Optional<String> getDefaultValue() {
        return Optional.ofNullable(defaultValue.get());
    }

    @Override
    public boolean isEdited() {
        return super.isEdited() || !value.equals(original);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth,
                                   int entryHeight, int mouseX, int mouseY, boolean isHovered, float delta) {
        super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        resetButton.active = isEditable() && !value.equals(defaultValue.get());
        resetButton.setY(y);
        pickButton.active = isEditable();
        pickButton.setY(y);
        pickButton.setMessage(label.apply(value));
        Component name = getDisplayedFieldName();
        if (font.isBidirectional()) {
            graphics.text(font, name.getVisualOrderText(),
                    minecraft.getWindow().getGuiScaledWidth() - x - font.width(name), y + 6, getPreferredTextColor());
            resetButton.setX(x);
            pickButton.setX(x + resetButton.getWidth() + 2);
        } else {
            graphics.text(font, name.getVisualOrderText(), x, y + 6, getPreferredTextColor());
            resetButton.setX(x + entryWidth - resetButton.getWidth());
            pickButton.setX(x + entryWidth - CONTROLS_WIDTH);
        }
        pickButton.setWidth(CONTROLS_WIDTH - resetButton.getWidth() - 2);
        resetButton.extractRenderState(graphics, mouseX, mouseY, delta);
        pickButton.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return widgets;
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return widgets;
    }
}
