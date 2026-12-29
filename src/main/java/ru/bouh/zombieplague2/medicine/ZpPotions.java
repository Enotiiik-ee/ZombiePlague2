package ru.bouh.zombieplague2.medicine;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import ru.bouh.zombieplague2.registry.ZpEffects;

/**
 * Maps 1.7.10 numeric potion ids (used by PotionEffect(...) in ItemsZp) to 1.20.1 MobEffects.
 * 25..33 are the mod's own effects (ZpEffects).
 */
public final class ZpPotions {
    public static MobEffect byLegacyId(int id) {
        return switch (id) {
            case 1 -> MobEffects.MOVEMENT_SPEED;
            case 2 -> MobEffects.MOVEMENT_SLOWDOWN;
            case 3 -> MobEffects.DIG_SPEED;
            case 4 -> MobEffects.DIG_SLOWDOWN;
            case 5 -> MobEffects.DAMAGE_BOOST;
            case 9 -> MobEffects.CONFUSION;
            case 10 -> MobEffects.REGENERATION;
            case 11 -> MobEffects.DAMAGE_RESISTANCE;
            case 15 -> MobEffects.BLINDNESS;
            case 16 -> MobEffects.NIGHT_VISION;
            case 17 -> MobEffects.HUNGER;
            case 18 -> MobEffects.WEAKNESS;
            case 19 -> MobEffects.POISON;
            case 20 -> MobEffects.WITHER;
            case 25 -> ZpEffects.BETTER_VISION.get();
            case 26 -> ZpEffects.ZOMBIE_PLAGUE.get();
            case 27 -> ZpEffects.BROKEN_LEG.get();
            case 28 -> ZpEffects.BLEEDING.get();
            case 29 -> ZpEffects.ADRENALINE.get();
            case 30 -> ZpEffects.BROKEN_LEG_IMMUNE.get();
            case 31 -> ZpEffects.DEHYDRATION.get();
            case 32 -> ZpEffects.TIRE.get();
            case 33 -> ZpEffects.ANTIRADIATION.get();
            default -> throw new IllegalArgumentException("Unknown 1.7.10 potion id: " + id);
        };
    }

    private ZpPotions() {
    }
}
