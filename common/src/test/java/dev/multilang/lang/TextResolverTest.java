package dev.multilang.lang;

import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TextResolverTest {
    private static final Map<String, String> ES = Map.of(
            "item.minecraft.diamond_sword", "Espada de diamante",
            "block.minecraft.player_head.named", "Cabeza de %s",
            "test.positional", "%2$s y %1$s al 100%%",
            "test.nested", "Poción de %s",
            "effect.minecraft.speed", "velocidad",
            "enchantment.minecraft.sharpness", "Filo",
            "enchantment.level.5", "V");

    private static String resolve(Component component) {
        return TextResolver.resolve(component, ES::get);
    }

    @Test
    void simpleKey() {
        assertEquals("Espada de diamante", resolve(Component.translatable("item.minecraft.diamond_sword")));
    }

    @Test
    void missingKeyReturnsNull() {
        assertNull(resolve(Component.translatable("item.minecraft.unknown")));
    }

    @Test
    void literalArgument() {
        assertEquals("Cabeza de Steve",
                resolve(Component.translatable("block.minecraft.player_head.named", "Steve")));
    }

    @Test
    void positionalArgumentsAndEscapedPercent() {
        assertEquals("b y a al 100%", resolve(Component.translatable("test.positional", "a", "b")));
    }

    @Test
    void nestedTranslatableArgument() {
        assertEquals("Poción de velocidad", resolve(Component.translatable("test.nested",
                Component.translatable("effect.minecraft.speed"))));
    }

    @Test
    void missingNestedKeyReturnsNull() {
        assertNull(resolve(Component.translatable("test.nested", Component.translatable("effect.minecraft.nope"))));
    }

    @Test
    void literalWithTranslatableSibling() {
        assertEquals("[Espada de diamante]", resolve(Component.literal("[")
                .append(Component.translatable("item.minecraft.diamond_sword")).append("]")));
    }

    @Test
    void enchantmentWithLevel() {
        // Built the same way as Enchantment.getFullname: description, a space, then the level.
        assertEquals("Filo V", resolve(Component.translatable("enchantment.minecraft.sharpness")
                .append(" ").append(Component.translatable("enchantment.level.5"))));
    }

    @Test
    void enchantmentWithMissingLevelReturnsNull() {
        assertNull(resolve(Component.translatable("enchantment.minecraft.sharpness")
                .append(" ").append(Component.translatable("enchantment.level.11"))));
    }

    @Test
    void missingArgumentReturnsNull() {
        assertNull(resolve(Component.translatable("block.minecraft.player_head.named")));
    }
}
