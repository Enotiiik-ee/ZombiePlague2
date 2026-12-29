package ru.bouh.zombieplague2.registry;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * Custom potion effects of 1.7.10 (ru.BouH_.effects, registered in CommonProxy.registerEffects).
 * Numeric ids of 1.7.10 and colours are kept in the comments.
 * The MobEffect constructor is protected, hence the anonymous subclasses.
 */
public final class ZpEffects {
    public static final DeferredRegister<MobEffect> REGISTRY =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ZombiePlague2Mod.MODID);

    /** 1.7.10 id 25, good, colour 64154 (EffectBetterVision). */
    public static final RegistryObject<MobEffect> BETTER_VISION = REGISTRY.register("better_vision",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 64154) {});

    /** 1.7.10 id 26, bad, colour 8421376 (EffectZombiePlague); behaviour in ZpEffectEvents. */
    public static final RegistryObject<MobEffect> ZOMBIE_PLAGUE = REGISTRY.register("zombie_plague",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 8421376) {});

    /** 1.7.10 id 27, bad, colour 16770229 (EffectBrokenLeg): movement speed -0.07, multiply total. */
    public static final RegistryObject<MobEffect> BROKEN_LEG = REGISTRY.register("broken_leg", ZpEffects::brokenLeg);

    /** 1.7.10 id 28, bad, colour 16711680 (EffectBleeding); behaviour in ZpEffectEvents. */
    public static final RegistryObject<MobEffect> BLEEDING = REGISTRY.register("bleeding",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 16711680) {});

    /** 1.7.10 id 29, good, colour 16737095 (EffectAdrenaline); behaviour in ZpEffectEvents. */
    public static final RegistryObject<MobEffect> ADRENALINE = REGISTRY.register("adrenaline",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 16737095) {});

    /** 1.7.10 id 30, good, colour 10025880 (EffectBrokenLegImmune). */
    public static final RegistryObject<MobEffect> BROKEN_LEG_IMMUNE = REGISTRY.register("broken_leg_immune",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 10025880) {});

    /** 1.7.10 id 31, good, colour 9419919 (EffectDehydration). */
    public static final RegistryObject<MobEffect> DEHYDRATION = REGISTRY.register("dehydration",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 9419919) {});

    /** 1.7.10 id 32, good, colour 11909297 (EffectTire). */
    public static final RegistryObject<MobEffect> TIRE = REGISTRY.register("tire",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 11909297) {});

    /** 1.7.10 id 33, good, colour 14730263 (EffectAntiradiation). */
    public static final RegistryObject<MobEffect> ANTIRADIATION = REGISTRY.register("antiradiation",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 14730263) {});

    private static MobEffect brokenLeg() {
        MobEffect effect = new MobEffect(MobEffectCategory.HARMFUL, 16770229) {};
        // 1.7.10: SharedMonsterAttributes.movementSpeed, UUID 7107DE5E-7CE8-4030-940E-514C1F160890,
        // amount -0.07000000596046448, operation 2 (multiply total)
        effect.addAttributeModifier(Attributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890",
                -0.07000000596046448D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        return effect;
    }

    private ZpEffects() {
    }
}
