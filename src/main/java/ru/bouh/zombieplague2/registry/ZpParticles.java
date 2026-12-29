package ru.bouh.zombieplague2.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * 1.7.10 EntityParticle* types used by the gun client FX: spark, gun smoke, custom ammo cloud
 * (grey and soda pink) and ejected shell. Providers live in client/ZpClientParticles.
 */
public final class ZpParticles {
    public static final DeferredRegister<ParticleType<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, ZombiePlague2Mod.MODID);
    public static final RegistryObject<SimpleParticleType> SPARK = REGISTRY.register("spark", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> GUN_SMOKE = REGISTRY.register("gun_smoke", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> CUSTOM_CLOUD = REGISTRY.register("custom_cloud", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> SODA_CLOUD = REGISTRY.register("soda_cloud", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> SHELL = REGISTRY.register("shell", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> BLOOD = REGISTRY.register("blood", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> BLOOD_HEADSHOT = REGISTRY.register("blood_headshot", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> BULLET_SMOKE = REGISTRY.register("bullet_smoke", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> HOLE = REGISTRY.register("hole", () -> new SimpleParticleType(false));
    /** 1.7.10 EntityParticleColoredCloud (explosion smoke, ParticleCloud): colour and scale via pending fields. */
    public static final RegistryObject<SimpleParticleType> COLORED_CLOUD = REGISTRY.register("colored_cloud", () -> new SimpleParticleType(false));
    /** 1.7.10 EntityParticleFlame (explosion flames): scale via pending field. */
    public static final RegistryObject<SimpleParticleType> ZP_FLAME = REGISTRY.register("zp_flame", () -> new SimpleParticleType(false));
    /** 1.7.10 EntityParticleFlareFlame (flare projectile flame, red, scale 7.0): scale via pending field. */
    public static final RegistryObject<SimpleParticleType> FLARE_FLAME = REGISTRY.register("flare_flame", () -> new SimpleParticleType(false));
    /** 1.7.10 EntityParticleFlareFlame2 (airdrop marker flame, blue, scale 4.0). */
    public static final RegistryObject<SimpleParticleType> FLARE_FLAME2 = REGISTRY.register("flare_flame2", () -> new SimpleParticleType(false));
    /** 1.7.10 EntityParticleSand (sand storm specks, rgb 0.8/0.8/0.6). */
    public static final RegistryObject<SimpleParticleType> SAND = REGISTRY.register("sand", () -> new SimpleParticleType(false));

    private ZpParticles() {
    }
}
