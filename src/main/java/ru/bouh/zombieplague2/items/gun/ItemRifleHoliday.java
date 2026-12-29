package ru.bouh.zombieplague2.items.gun;

import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;

/**
 * 1.7.10 ru.BouH_.items.gun.ItemRifleHoliday: rifle without a repair recipe (used by scare_gun and
 * caramel_gun; their custom tooltip lines are added in ZpGuns).
 */
public class ItemRifleHoliday extends ItemRifle {
    public ItemRifleHoliday(
            Properties properties,
            String name,
            String shootSound,
            String reloadSound,
            int ammo,
            int cdReload,
            int damage,
            int cdShoot,
            int maxDistance,
            int effectiveDistance,
            float recoilVertical,
            float recoilHorizontal,
            float inaccuracy,
            float inaccuracyInAim,
            float addInaccuracyStep,
            float maxAddInaccuracy,
            float jamChance,
            boolean shouldDropShell,
            boolean isAutomatic,
            AAmmo ammoItem
    ) {
        super(properties, name, shootSound, reloadSound, ammo, cdReload, damage, cdShoot, maxDistance,
                effectiveDistance, recoilVertical, recoilHorizontal, inaccuracy, inaccuracyInAim,
                addInaccuracyStep, maxAddInaccuracy, jamChance, shouldDropShell, isAutomatic, ammoItem);
    }

    @Override
    protected void addRepair() {
    }
}
