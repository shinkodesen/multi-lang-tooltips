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
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * The "hide/show game language" key (K by default, rebindable in Controls). Each loader registers
 * {@link #KEY} and calls {@link #onClientTick()} every tick and {@link #onScreenKeyPressed} for key
 * presses inside screens, so the key also works while an inventory is open.
 */
public final class MainLanguageToggle {
    public static final KeyMapping KEY = new KeyMapping("key.multilang.toggle_main_language",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.multilang");

    private MainLanguageToggle() {}

    /** Handles presses outside screens (in screens, vanilla doesn't count them as clicks). */
    public static void onClientTick() {
        while (KEY.consumeClick()) {
            toggle();
        }
    }

    /** Handles presses inside screens, except while typing text. */
    public static void onScreenKeyPressed(Screen screen, int keyCode, int scanCode) {
        if (KEY.matches(keyCode, scanCode) && !isTyping(screen)) {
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
            minecraft.player.displayClientMessage(Component.translatable(hidden
                    ? "multilang.toggle.main_language_hidden"
                    : "multilang.toggle.main_language_shown").withStyle(ChatFormatting.GRAY), true);
        }
    }
}
