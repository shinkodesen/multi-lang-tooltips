package dev.multilang.config;

import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/** When an optional tooltip extra (like enchantment translations) is shown. */
public enum ModifierKey {
    SHIFT("multilang.tooltip.hold_shift"),
    CONTROL("multilang.tooltip.hold_control"),
    ALT("multilang.tooltip.hold_alt"),
    ALWAYS(null),
    NEVER(null);

    private final @Nullable String hintKey;

    ModifierKey(@Nullable String hintKey) {
        this.hintKey = hintKey;
    }

    public boolean isActive() {
        Minecraft minecraft = Minecraft.getInstance();
        return switch (this) {
            case SHIFT -> minecraft.hasShiftDown();
            case CONTROL -> minecraft.hasControlDown();
            case ALT -> minecraft.hasAltDown();
            case ALWAYS -> true;
            case NEVER -> false;
        };
    }

    /** Translation key for a "Hold <key> for translations" hint, or {@code null} if no key is involved. */
    public @Nullable String hintKey() {
        return hintKey;
    }
}
