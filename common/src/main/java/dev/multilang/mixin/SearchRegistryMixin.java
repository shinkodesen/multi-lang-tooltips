package dev.multilang.mixin;

import dev.multilang.search.WrappedTreeSupplier;
import net.minecraft.client.searchtree.SearchRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Wraps the creative-search and recipe-book search trees as the game registers them, so both also
 * match names in the second language. The supplier argument is replaced in place (never by calling
 * {@code register} again), so this stacks with other mods that wrap it too, such as ModernFix's
 * lazy search trees.
 */
@Mixin(SearchRegistry.class)
abstract class SearchRegistryMixin {
    @ModifyVariable(method = "register", at = @At("HEAD"), argsOnly = true)
    @SuppressWarnings({"unchecked", "rawtypes"})
    private SearchRegistry.TreeBuilderSupplier multilang$wrapSearchTree(SearchRegistry.TreeBuilderSupplier supplier,
                                                                        SearchRegistry.Key key) {
        WrappedTreeSupplier<?> wrapped = WrappedTreeSupplier.wrap(key, supplier);
        return wrapped != null ? wrapped : supplier;
    }
}
