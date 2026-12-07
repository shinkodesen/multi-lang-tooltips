package dev.multilang.mixin;

import dev.multilang.search.SessionSearchWrapper;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Makes the creative-search and recipe-book search trees also match names in the second language.
 * The game builds those trees in the background; this notes which items each one is built from and
 * wraps the tree the getters return. Only return values are changed, so other mods that touch these
 * methods are left alone. NeoForge's per-tab overloads are wrapped by a mixin in the NeoForge module.
 */
@Mixin(SessionSearchTrees.class)
abstract class SessionSearchTreesMixin implements SessionSearchWrapper.Holder {
    @Unique
    private final SessionSearchWrapper multilang$wrapper = new SessionSearchWrapper();

    @Override
    public SessionSearchWrapper multilang$searchWrapper() {
        return multilang$wrapper;
    }

    @Inject(method = "updateCreativeTooltips(Lnet/minecraft/core/HolderLookup$Provider;Ljava/util/List;)V",
            at = @At("HEAD"))
    private void multilang$creativeContents(HolderLookup.Provider registries, List<ItemStack> items, CallbackInfo ci) {
        multilang$wrapper.creativeContents(null, items);
    }

    @Inject(method = "updateRecipes", at = @At("HEAD"))
    private void multilang$recipeContents(ClientRecipeBook book, RegistryAccess.Frozen registries, CallbackInfo ci) {
        multilang$wrapper.recipeContents(book.getCollections());
    }

    @Inject(method = "creativeNameSearch()Lnet/minecraft/client/searchtree/SearchTree;",
            at = @At("RETURN"), cancellable = true)
    private void multilang$wrapCreative(CallbackInfoReturnable<SearchTree<ItemStack>> cir) {
        cir.setReturnValue(multilang$wrapper.creative(null, cir.getReturnValue()));
    }

    @Inject(method = "recipes", at = @At("RETURN"), cancellable = true)
    private void multilang$wrapRecipes(CallbackInfoReturnable<SearchTree<RecipeCollection>> cir) {
        cir.setReturnValue(multilang$wrapper.recipes(cir.getReturnValue()));
    }
}
