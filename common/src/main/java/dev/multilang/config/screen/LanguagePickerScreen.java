package dev.multilang.config.screen;

import dev.multilang.config.MultiLangConfig;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Picks the second language from a searchable list, laid out like the game's own language screen.
 * Done (or double-clicking a language, or Enter) hands the choice back to the settings screen;
 * Cancel and Escape leave it unchanged. Nothing is saved until Save is clicked in the settings.
 */
final class LanguagePickerScreen extends Screen {
    private static final int ROW_HEIGHT = 18;
    private static final int SEARCH_WIDTH = 200;
    private static final int BUTTON_WIDTH = 150;
    private static final int TITLE_Y = 10;
    private static final int SEARCH_Y = 24;
    /** The list runs from just below the search box to just above the buttons. */
    private static final int LIST_TOP = SEARCH_Y + 20 + 6;
    private static final int FOOTER_HEIGHT = 33;

    private final Screen parent;
    private final String initial;
    private final Consumer<String> onDone;
    private final Function<String, Component> label;
    private @Nullable EditBox search;
    private @Nullable LanguageList list;
    /** Kept across a resize, which rebuilds the widgets. */
    private String query = "";

    LanguagePickerScreen(Screen parent, Component title, String initial, Function<String, Component> label,
                         Consumer<String> onDone) {
        super(title);
        this.parent = parent;
        this.initial = initial;
        this.label = label;
        this.onDone = onDone;
    }

    @Override
    protected void init() {
        String selected = list != null && list.getSelected() != null ? list.getSelected().code : initial;
        list = new LanguageList(minecraft, selected);
        addWidget(list);

        search = new EditBox(font, (width - SEARCH_WIDTH) / 2, SEARCH_Y, SEARCH_WIDTH, 20, Component.empty());
        // The game's own "Search..." hint (from the recipe book), already translated into every language.
        search.setHint(Component.translatable("gui.recipebook.search_hint"));
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            if (list != null) {
                list.filter(text);
            }
        });
        addRenderableWidget(search);
        list.filter(query);

        int buttonY = height - FOOTER_HEIGHT + 6;
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> done())
                .bounds(width / 2 - BUTTON_WIDTH - 4, buttonY, BUTTON_WIDTH, 20)
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(width / 2 + 4, buttonY, BUTTON_WIDTH, 20)
                .build());
        setInitialFocus(search);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        if (list != null) {
            list.render(graphics, mouseX, mouseY, delta);
        }
        graphics.drawCenteredString(font, title, width / 2, TITLE_Y, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private void done() {
        LanguageList.Entry selected = list == null ? null : list.getSelected();
        if (selected != null) {
            onDone.accept(selected.code);
        }
        onClose();
    }

    /** "None" first, then every language the game offers, in the game's own order. */
    private final class LanguageList extends ObjectSelectionList<LanguageList.Entry> {
        private final List<Entry> all = new ArrayList<>();

        LanguageList(Minecraft minecraft, String selected) {
            super(minecraft, LanguagePickerScreen.this.width, LanguagePickerScreen.this.height,
                    LIST_TOP, LanguagePickerScreen.this.height - FOOTER_HEIGHT, ROW_HEIGHT);
            Component none = label.apply(MultiLangConfig.NO_LANGUAGE);
            all.add(new Entry(MultiLangConfig.NO_LANGUAGE, none, none.getString() + " " + MultiLangConfig.NO_LANGUAGE));
            for (Map.Entry<String, LanguageInfo> language : minecraft.getLanguageManager().getLanguages().entrySet()) {
                LanguageInfo info = language.getValue();
                all.add(new Entry(language.getKey(), info.toComponent(),
                        info.name() + " " + info.region() + " " + language.getKey()));
            }
            all.forEach(this::addEntry);
            all.stream().filter(entry -> entry.code.equals(selected)).findFirst().ifPresent(entry -> {
                setSelected(entry);
                centerScrollOn(entry);
            });
        }

        /** Keeps the languages whose name, region or code contains the text. */
        void filter(String text) {
            String query = text.trim().toLowerCase(Locale.ROOT);
            List<Entry> shown = all.stream()
                    .filter(entry -> query.isEmpty() || entry.searchText.contains(query))
                    .toList();
            Entry selected = getSelected();
            replaceEntries(shown); // also clears the selection
            if (selected != null && shown.contains(selected)) {
                setSelected(selected);
            }
            setScrollAmount(getScrollAmount()); // clamps to the shorter list
        }

        @Override
        public int getRowWidth() {
            return super.getRowWidth() + 50;
        }

        final class Entry extends ObjectSelectionList.Entry<Entry> {
            final String code;
            private final Component name;
            /** Lower-case name, region and code, matched against the search text. */
            private final String searchText;
            /** When this row was last clicked, to spot a double-click (as the game's language screen does). */
            private long lastClickTime;

            Entry(String code, Component name, String searchText) {
                this.code = code;
                this.name = name;
                this.searchText = searchText.toLowerCase(Locale.ROOT);
            }

            @Override
            public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
                               int mouseX, int mouseY, boolean hovered, float delta) {
                graphics.drawCenteredString(font, name, LanguageList.this.width / 2,
                        top + height / 2 - font.lineHeight / 2, 0xFFFFFF);
            }

            @Override
            public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
                if (CommonInputs.selected(keyCode)) {
                    setSelected(this);
                    done();
                    return true;
                }
                return super.keyPressed(keyCode, scanCode, modifiers);
            }

            @Override
            public boolean mouseClicked(double mouseX, double mouseY, int button) {
                setSelected(this);
                long now = Util.getMillis();
                if (now - lastClickTime < 250L) {
                    done();
                }
                lastClickTime = now;
                return true;
            }

            @Override
            public Component getNarration() {
                return Component.translatable("narrator.select", name);
            }
        }
    }
}
