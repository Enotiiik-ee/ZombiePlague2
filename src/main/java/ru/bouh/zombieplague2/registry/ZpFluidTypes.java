package ru.bouh.zombieplague2.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

import java.util.function.Consumer;

/**
 * Fluid types of the four 1.7.10 fluids (FluidsZp):
 * newLava (luminosity 15, density 3000, viscosity 6000, temperature 1300),
 * acid (viscosity 1000, density 1000),
 * toxicWater (viscosity 1000, density 1000, temperature 600),
 * portal (luminosity 8, viscosity 1000, density 1000).
 * Registered in the forge:fluid_type registry.
 */
public final class ZpFluidTypes {
    public static final DeferredRegister<FluidType> REGISTRY =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, ZombiePlague2Mod.MODID);

    private static final ResourceLocation LAVA_STILL = new ResourceLocation("minecraft", "block/lava_still");
    private static final ResourceLocation LAVA_FLOW = new ResourceLocation("minecraft", "block/lava_flow");

    private static ResourceLocation fluidTex(String name) {
        return new ResourceLocation(ZombiePlague2Mod.MODID, "block/fluid/" + name);
    }

    private static FluidType type(FluidType.Properties properties, ResourceLocation still, ResourceLocation flowing) {
        return new FluidType(properties) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return still;
                    }

                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return flowing;
                    }
                });
            }
        };
    }

    public static final RegistryObject<FluidType> NEW_LAVA = REGISTRY.register("new_lava", () -> type(
            FluidType.Properties.create().lightLevel(15).density(3000).viscosity(6000).temperature(1300), LAVA_STILL, LAVA_FLOW));

    public static final RegistryObject<FluidType> ACID = REGISTRY.register("acid", () -> type(
            FluidType.Properties.create().density(1000).viscosity(1000), fluidTex("acid"), fluidTex("acid_flow")));

    public static final RegistryObject<FluidType> TOXIC_WATER = REGISTRY.register("toxic_water", () -> type(
            FluidType.Properties.create().density(1000).viscosity(1000).temperature(600),
            fluidTex("toxicwater"), fluidTex("toxicwater_flow")));

    public static final RegistryObject<FluidType> PORTAL = REGISTRY.register("portal", () -> type(
            FluidType.Properties.create().lightLevel(8).density(1000).viscosity(1000), fluidTex("portal"), fluidTex("portal")));

    private ZpFluidTypes() {
    }
}
