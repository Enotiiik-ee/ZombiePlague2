package ru.bouh.zombieplague2.medicine;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * 1.7.10 PotionEffect(id, duration[, amplifier]) using 1.7.10 numeric potion ids.
 * Duration -1 means "remove the effect" (1.7.10 items call removePotionEffect for it).
 */
public record LegacyPotionEffect(int legacyId, int duration, int amplifier) {
    public static LegacyPotionEffect of(int legacyId, int duration) {
        return new LegacyPotionEffect(legacyId, duration, 0);
    }

    public void applyTo(LivingEntity entity) {
        MobEffect effect = ZpPotions.byLegacyId(this.legacyId);
        if (this.duration == -1) {
            entity.removeEffect(effect);
        } else {
            entity.addEffect(new MobEffectInstance(effect, this.duration, this.amplifier));
        }
    }
}
