package dev.multilang.neoforge.mixin;

import dev.multilang.search.SessionSearchWrapper;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * NeoForge gives creative tabs with their own search bar their own search tree, picked by key, and
 * its creative screen only calls these keyed overloads. Wraps them the same way the common mixin
 * wraps vanilla's (which also adds the {@link SessionSearchWrapper.Holder} this uses).
 */
@Mixin(SessionSearchTrees.class)
abstract class NeoForgeSessionSearchTreesMixin {
    @Inject(method = "updateCreativeTooltips(Lnet/minecraft/core/HolderLookup$Provider;Ljava/util/List;Lnet/minecraft/client/multiplayer/SessionSearchTrees$Key;)V",
            at = @At("HEAD"))
    private void multilang$creativeContentsForTab(HolderLookup.Provider registries, List<ItemStack> items,
                                                  SessionSearchTrees.Key key, CallbackInfo ci) {
        multilang$wrapper().creativeContents(key, items);
    }

    @Inject(method = "creativeNameSearch(Lnet/minecraft/client/multiplayer/SessionSearchTrees$Key;)Lnet/minecraft/client/searchtree/SearchTree;",
            at = @At("RETURN"), cancellable = true)
    private void multilang$wrapCreativeForTab(SessionSearchTrees.Key key, CallbackInfoReturnable<SearchTree<ItemStack>> cir) {
        cir.setReturnValue(multilang$wrapper().creative(key, cir.getReturnValue()));
    }

    private SessionSearchWrapper multilang$wrapper() {
        return ((SessionSearchWrapper.Holder) this).multilang$searchWrapper();
    }
}
