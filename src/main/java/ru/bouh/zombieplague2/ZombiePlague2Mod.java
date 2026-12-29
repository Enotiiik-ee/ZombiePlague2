package ru.bouh.zombieplague2;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import ru.bouh.zombieplague2.items.gun.ZpGuns;
import ru.bouh.zombieplague2.items.gun.modules.ZpModules;
import ru.bouh.zombieplague2.network.ZpNetwork;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;
import ru.bouh.zombieplague2.registry.ZpBlocks;
import ru.bouh.zombieplague2.registry.ZpCreativeTabs;
import ru.bouh.zombieplague2.registry.ZpEffects;
import ru.bouh.zombieplague2.registry.ZpFluidTypes;
import ru.bouh.zombieplague2.registry.ZpFluids;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * Entry point of the 1.20.1 Forge port of Zombie Plague Mod 2.
 * The original 1.7.10 mod was written by alfabouh (modid zombieplague2, version 1.6.35_1).
 * Content is ported in small batches and verified against 1.7.10 (see docs/content-map.md).
 */
@Mod(ZombiePlague2Mod.MODID)
public class ZombiePlague2Mod {
    public static final String MODID = "zombieplague2";
    public static final String VERSION = "1.6.35_1";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ZombiePlague2Mod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        ZpFluidTypes.REGISTRY.register(modEventBus);
        ZpFluids.REGISTRY.register(modEventBus);
        ZpEffects.REGISTRY.register(modEventBus);
        ZpBlocks.REGISTRY.register(modEventBus);
        ZpItems.REGISTRY.register(modEventBus);
        // ZpModules must register before ZpGuns: gun suppliers call ZpModules.X.get() while
        // the RegisterEvent for items is still dispatching (previous order threw
        // "Registry Object not present: zombieplague2:laser").
        ZpModules.REGISTRY.register(modEventBus);
        ZpGuns.REGISTRY.register(modEventBus);
        ZpCreativeTabs.REGISTRY.register(modEventBus);
        ZpBlockEntities.REGISTRY.register(modEventBus);
        ZpSounds.REGISTRY.register(modEventBus);
        ru.bouh.zombieplague2.registry.ZpParticles.REGISTRY.register(modEventBus);
        ru.bouh.zombieplague2.registry.ZpEntities.REGISTRY.register(modEventBus);
        ru.bouh.zombieplague2.recipes.ZpRecipes.REGISTRY.register(modEventBus);
        ru.bouh.zombieplague2.registry.ZpOreFeatures.REGISTRY.register(modEventBus);
        ru.bouh.zombieplague2.gameplay.ZpGameRules.init();
        context.registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                ru.bouh.zombieplague2.config.ZpConfig.SPEC);
        ZpNetwork.register();
        LOGGER.info("Zombie Plague Mod 2 {} (1.20.1 port) loading: fluids/blocks/items/block entities attached", VERSION);
    }
}
