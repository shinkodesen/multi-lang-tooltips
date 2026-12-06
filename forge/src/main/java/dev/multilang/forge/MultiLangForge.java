package dev.multilang.forge;

import dev.multilang.MultiLang;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * Forge entrypoint. The mod is client-only: on a dedicated server it loads and does nothing,
 * and client classes are kept in {@link MultiLangForgeClient} so the server never touches them.
 */
@Mod(MultiLang.MOD_ID)
public final class MultiLangForge {
    // FMLJavaModLoadingContext.get() is deprecated in newer Forge builds, but its replacement
    // (constructor injection) is missing from older 1.20.1 builds that modpacks still use.
    @SuppressWarnings("removal")
    public MultiLangForge() {
        if (FMLEnvironment.dist.isClient()) {
            MultiLangForgeClient.init(FMLJavaModLoadingContext.get().getModEventBus());
        }
    }
}
