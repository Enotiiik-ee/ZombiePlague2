package ru.bouh.zombieplague2.items.gun.base.fun;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.items.gun.ItemShotgunNomag;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;

/**
 * 1.7.10 ItemSodaGun: soda shotgun (4 shells, ASodaAmmo pink clouds, soda_s sound).
 * 1.7.10 tinted the muzzle flash with GL11.glColor4f(0.8F, 0.0F, 1.0F, 1.0F) for the first-person
 * and 3D flash; the 1.20.1 equivalent belongs to GunItemRender (render subbatch), so the colour
 * override is left as a comment there.
 */
public class ItemSodaGun extends ItemShotgunNomag {
    public ItemSodaGun(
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
    public boolean addTranslateMuzzle1st(Player player, ItemStack stack) {
        // 1.7.10: GL11.glColor4f(0.8F, 0.0F, 1.0F, 1.0F) before the super call.
        return super.addTranslateMuzzle1st(player, stack);
    }

    @Override
    public boolean addTranslateMuzzle3d(Player player, ItemStack stack) {
        // 1.7.10: GL11.glColor4f(0.8F, 0.0F, 1.0F, 1.0F) before the super call.
        return super.addTranslateMuzzle3d(player, stack);
    }
}
