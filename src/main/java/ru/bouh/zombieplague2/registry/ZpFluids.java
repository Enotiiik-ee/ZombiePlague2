package ru.bouh.zombieplague2.registry;

import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.blocks.ZpPortalBlock;

/**
 * The four fluids of 1.7.10 FluidsZp: newLava, acid, toxicWater, portal (snake_case ids in 1.20.1).
 *
 * <p>1.7.10 BlockFluidClassic quanta per block: newLava 9, acid 12, toxicWater 14, portal 0.
 * In 1.20.1 the flow distance is limited by the 8 vanilla fluid levels, so newLava/acid/toxicWater
 * flow 7 blocks (levelDecreasePerBlock = 1); portal uses a non-spreading fluid (quanta 0).
 * Buckets are added later with the item batch; until then the bucket of all four fluids is the empty bucket.
 */
public final class ZpFluids {
    public static final DeferredRegister<Fluid> REGISTRY =
            DeferredRegister.create(ForgeRegistries.FLUIDS, ZombiePlague2Mod.MODID);

    public static final RegistryObject<Fluid> NEW_LAVA = REGISTRY.register("new_lava", () -> new ForgeFlowingFluid.Source(Props.NEW_LAVA));
    public static final RegistryObject<Fluid> NEW_LAVA_FLOW = REGISTRY.register("new_lava_flow", () -> new ForgeFlowingFluid.Flowing(Props.NEW_LAVA));

    public static final RegistryObject<Fluid> ACID = REGISTRY.register("acid", () -> new ForgeFlowingFluid.Source(Props.ACID));
    public static final RegistryObject<Fluid> ACID_FLOW = REGISTRY.register("acid_flow", () -> new ForgeFlowingFluid.Flowing(Props.ACID));

    public static final RegistryObject<Fluid> TOXIC_WATER = REGISTRY.register("toxic_water", () -> new ForgeFlowingFluid.Source(Props.TOXIC_WATER));
    public static final RegistryObject<Fluid> TOXIC_WATER_FLOW = REGISTRY.register("toxic_water_flow", () -> new ForgeFlowingFluid.Flowing(Props.TOXIC_WATER));

    public static final RegistryObject<Fluid> PORTAL = REGISTRY.register("portal", () -> new ZpPortalBlock.PortalFluidSource(Props.PORTAL));
    public static final RegistryObject<Fluid> PORTAL_FLOW = REGISTRY.register("portal_flow", () -> new ZpPortalBlock.PortalFluidFlowing(Props.PORTAL));

    /**
     * Holder for the fluid properties: initialised lazily (when the fluid registry entries are
     * created), so it can safely reference the RegistryObjects declared above.
     */
    private static final class Props {
        static final ForgeFlowingFluid.Properties NEW_LAVA =
                new ForgeFlowingFluid.Properties(ZpFluidTypes.NEW_LAVA, ZpFluids.NEW_LAVA, ZpFluids.NEW_LAVA_FLOW)
                        .block(() -> (LiquidBlock) ZpBlocks.LAVA_NEW.get())
                        .slopeFindDistance(4).levelDecreasePerBlock(1).explosionResistance(100.0F).tickRate(5);

        static final ForgeFlowingFluid.Properties ACID =
                new ForgeFlowingFluid.Properties(ZpFluidTypes.ACID, ZpFluids.ACID, ZpFluids.ACID_FLOW)
                        .block(() -> (LiquidBlock) ZpBlocks.ACID_BLOCK.get())
                        .bucket(() -> ZpItems.ACID_BUCKET.get())
                        .slopeFindDistance(4).levelDecreasePerBlock(1).explosionResistance(100.0F).tickRate(5);

        static final ForgeFlowingFluid.Properties TOXIC_WATER =
                new ForgeFlowingFluid.Properties(ZpFluidTypes.TOXIC_WATER, ZpFluids.TOXIC_WATER, ZpFluids.TOXIC_WATER_FLOW)
                        .block(() -> (LiquidBlock) ZpBlocks.TOXICWATER_BLOCK.get())
                        .bucket(() -> ZpItems.TOXICWATER_BUCKET.get())
                        .slopeFindDistance(4).levelDecreasePerBlock(1).explosionResistance(100.0F).tickRate(5);

        static final ForgeFlowingFluid.Properties PORTAL =
                new ForgeFlowingFluid.Properties(ZpFluidTypes.PORTAL, ZpFluids.PORTAL, ZpFluids.PORTAL_FLOW)
                        .block(() -> (LiquidBlock) ZpBlocks.PORTAL_ZP.get())
                        .slopeFindDistance(1).levelDecreasePerBlock(1).explosionResistance(1000.0F).tickRate(5);
    }

    private ZpFluids() {
    }
}
