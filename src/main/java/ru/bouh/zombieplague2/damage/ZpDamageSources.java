package ru.bouh.zombieplague2.damage;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 DamageSourceZp helpers converted to 1.20.1 resource-keyed damage sources.
 * Bullet sources keep the player as the causing entity (EntityDamageSource("bullet", player)).
 */
public final class ZpDamageSources {
    private ZpDamageSources() {
    }

    private static Holder<DamageType> holder(Level level, ResourceKey<DamageType> key) {
        return level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key);
    }

    public static DamageSource bullet(Level level, Entity player) {
        return new DamageSource(holder(level, ZpDamageTypes.BULLET), player);
    }

    public static DamageSource bulletHeadshot(Level level, Entity player) {
        return new DamageSource(holder(level, ZpDamageTypes.BULLET_HEADSHOT), player);
    }
}
