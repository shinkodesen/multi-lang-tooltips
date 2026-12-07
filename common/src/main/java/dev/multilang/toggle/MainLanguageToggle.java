package dev.multilang.toggle;

import com.mojang.blaze3d.platform.InputConstants;
import dev.multilang.config.MultiLangConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The "hide/show game language" key (unbound by default; set it in Controls or the mod's settings). Each loader registers
 * {@link #KEY} and calls {@link #onClientTick()} every tick and {@link #onScreenKeyPressed} for key
 * presses inside screens, so the key also works while an inventory is open.
 */
public final class MainLanguageToggle {
    /**
     * The Controls screen heading; its label is the lang key {@code key.category.multilang.main}.
     * Each loader adds it to the Controls screen its own way (Fabric: vanilla's register, NeoForge: an event).
     */
    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath("multilang", "main"));

    public static final KeyMapping KEY = new KeyMapping("key.multilang.toggle_main_language",
            InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);

    private MainLanguageToggle() {}

    /** The key {@link #KEY} is bound to ({@link InputConstants#UNKNOWN} when unbound). */
    public static InputConstants.Key boundKey() {
        return InputConstants.getKey(KEY.saveString());
    }

    /** Rebinds {@link #KEY} as the Controls screen does, and saves it to options.txt. */
    public static void setKey(InputConstants.Key key) {
        Minecraft minecraft = Minecraft.getInstance();
        KEY.setKey(key);
        KeyMapping.resetMapping();
        minecraft.options.save();
    }

    /** Handles presses outside screens (in screens, vanilla doesn't count them as clicks). */
    public static void onClientTick() {
        while (KEY.consumeClick()) {
            toggle();
        }
    }

    /** Handles presses inside screens, except while typing text. */
    public static void onScreenKeyPressed(Screen screen, KeyEvent event) {
        if (KEY.matches(event) && !isTyping(screen)) {
            toggle();
        }
    }

    /**
     * A text field has focus (chat, anvil, creative search: the creative search box is a child
     * widget but not the screen's focused element), or the screen edits text without one.
     */
    private static boolean isTyping(Screen screen) {
        if (screen instanceof AbstractSignEditScreen || screen instanceof BookEditScreen) {
            return true;
        }
        if (screen.getFocused() instanceof EditBox) {
            return true;
        }
        for (GuiEventListener child : screen.children()) {
            if (child instanceof EditBox box && box.isFocused() && box.isVisible()) {
                return true;
            }
        }
        return false;
    }

    private static void toggle() {
        boolean hidden = MultiLangConfig.toggleHideMainLanguage();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.sendOverlayMessage(Component.translatable(hidden
                    ? "multilang.toggle.main_language_hidden"
                    : "multilang.toggle.main_language_shown").withStyle(ChatFormatting.GRAY));
        }
    }
}
