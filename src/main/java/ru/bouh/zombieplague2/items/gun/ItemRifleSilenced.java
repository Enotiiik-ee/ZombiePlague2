package ru.bouh.zombieplague2.items.gun;

import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;

/** 1.7.10 ru.BouH_.items.gun.ItemRifleSilenced: rifle that is always silenced. */
public class ItemRifleSilenced extends ItemRifle {
    public ItemRifleSilenced(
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
    public boolean isSilenced(ItemStack stack) {
        return true;
    }
}
