package dev.multilang.compat.jade;

import dev.multilang.MultiLang;
import dev.multilang.config.MultiLangConfig;
import dev.multilang.lang.NameTranslator;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.Identifiers;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/**
 * Adds the second-language name directly beneath the name in Jade's popup, for blocks and entities.
 * With the game language hidden, it replaces the name instead.
 */
enum SecondLanguageNameProvider implements IBlockComponentProvider, IEntityComponentProvider {
    INSTANCE;

    static final ResourceLocation UID = new ResourceLocation(MultiLang.MOD_ID, "second_language_name");

    /** Jade's own object-name provider uses -10100; run right after it so our line sits beneath. */
    private static final int PRIORITY = -10099;

    /** Jade's server-data key for a container renamed at an anvil (e.g. a named chest). */
    private static final String JADE_GIVEN_NAME = "givenName";

    static @Nullable IWailaClientRegistration registration;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (MultiLangConfig.popupIntegration()) {
            show(tooltip, blockName(accessor));
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        if (MultiLangConfig.popupIntegration()) {
            show(tooltip, NameTranslator.translate(accessor.getEntity()));
        }
    }

    /** Picks the same name Jade shows (see Jade's ObjectNameProvider), then translates it. */
    private static @Nullable String blockName(BlockAccessor accessor) {
        CompoundTag serverData = accessor.getServerData();
        if (serverData != null && serverData.contains(JADE_GIVEN_NAME)) {
            return null; // renamed by the player
        }
        if (accessor.isFakeBlock()) {
            return NameTranslator.translate(accessor.getFakeBlock());
        }
        ItemStack picked = accessor.getPickedResult();
        if (registration != null && registration.shouldPick(accessor.getBlockState()) && !picked.isEmpty()) {
            return NameTranslator.translate(picked);
        }
        if (I18n.exists(accessor.getBlock().getDescriptionId())) {
            return NameTranslator.translate(accessor.getBlock().getName());
        }
        return picked.isEmpty() ? null : NameTranslator.translate(picked);
    }

    private static void show(ITooltip tooltip, @Nullable String translated) {
        if (translated == null) {
            return;
        }
        if (MultiLangConfig.hideMainLanguage()) {
            // Jade tags each element with the provider that added it, so this finds its name line.
            tooltip.remove(Identifiers.CORE_OBJECT_NAME);
            tooltip.add(0, IThemeHelper.get().title(translated), Identifiers.CORE_OBJECT_NAME);
        } else {
            tooltip.add(NameTranslator.style(Component.literal(translated)));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public int getDefaultPriority() {
        return PRIORITY;
    }
}
