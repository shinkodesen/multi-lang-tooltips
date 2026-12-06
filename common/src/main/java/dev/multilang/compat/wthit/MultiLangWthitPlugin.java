package dev.multilang.compat.wthit;

import dev.multilang.config.MultiLangConfig;
import dev.multilang.lang.NameTranslator;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IEntityAccessor;
import mcp.mobius.waila.api.IEntityComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * WTHIT integration. WTHIT finds this class through {@code waila_plugins.json} (the same file on
 * every loader) and only when WTHIT is installed, so nothing here loads without it.
 */
public final class MultiLangWthitPlugin implements IWailaClientPlugin {
    /** WTHIT's core plugin draws the name in the head section at priority 900; go right after it. */
    private static final int PRIORITY = 901;

    @Override
    public void register(IClientRegistrar registrar) {
        // The provider handles both, so name which registration each call is.
        registrar.head((IBlockComponentProvider) NameProvider.INSTANCE, Block.class, PRIORITY);
        registrar.head((IEntityComponentProvider) NameProvider.INSTANCE, Entity.class, PRIORITY);
    }

    private enum NameProvider implements IBlockComponentProvider, IEntityComponentProvider {
        INSTANCE;

        /** WTHIT's synced-data key for a container renamed at an anvil (e.g. a named chest). */
        private static final String WTHIT_CUSTOM_NAME = "customName";

        @Override
        public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            if (MultiLangConfig.popupIntegration()) {
                add(tooltip, blockLine(accessor));
            }
        }

        @Override
        public void appendHead(ITooltip tooltip, IEntityAccessor accessor, IPluginConfig config) {
            if (MultiLangConfig.popupIntegration()) {
                add(tooltip, NameTranslator.line((Entity) accessor.getEntity()));
            }
        }

        /** WTHIT shows the block's own name (see its core BlockProvider), so translate that. */
        private static @Nullable Component blockLine(IBlockAccessor accessor) {
            CompoundTag data = accessor.getData().raw();
            if (data.contains(WTHIT_CUSTOM_NAME)) {
                return null; // renamed by the player
            }
            return NameTranslator.line(accessor.getBlock().getName());
        }

        private static void add(ITooltip tooltip, @Nullable Component line) {
            if (line != null) {
                tooltip.addLine(line);
            }
        }
    }
}
