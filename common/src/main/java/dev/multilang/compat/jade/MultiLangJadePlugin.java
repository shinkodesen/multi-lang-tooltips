package dev.multilang.compat.jade;

import dev.multilang.MultiLang;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade integration. Jade finds this class itself (the "jade" entrypoint on Fabric, the annotation
 * on Forge/NeoForge) and only when Jade is installed, so nothing here loads without Jade.
 */
@WailaPlugin(MultiLang.MOD_ID)
public final class MultiLangJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        SecondLanguageNameProvider.registration = registration;
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(SecondLanguageNameProvider.ForBlock.INSTANCE, Block.class);
        registration.registerEntityComponent(SecondLanguageNameProvider.ForEntity.INSTANCE, Entity.class);
    }
}
