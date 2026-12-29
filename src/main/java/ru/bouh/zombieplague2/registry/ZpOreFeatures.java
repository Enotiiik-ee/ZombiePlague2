package ru.bouh.zombieplague2.registry;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.world.ore.DiamondCaveOreFeature;
import ru.bouh.zombieplague2.world.ore.TitanOreFeature;
import ru.bouh.zombieplague2.world.ore.UranOreFeature;

/**
 * Custom worldgen features of the 1.7.10 ore generators (world.ore.*). Copper uses the vanilla
 * minecraft:ore configured feature; titan/uranium/diamond keep their 1.7.10 placement rules.
 */
public final class ZpOreFeatures {
    public static final DeferredRegister<Feature<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.FEATURES, ZombiePlague2Mod.MODID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TITAN_ORE =
            REGISTRY.register("titan_ore", TitanOreFeature::new);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> URAN_ORE =
            REGISTRY.register("uran_ore", UranOreFeature::new);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> DIAMOND_CAVE_ORE =
            REGISTRY.register("diamond_cave_ore", DiamondCaveOreFeature::new);

    private ZpOreFeatures() {
    }
}
