package ru.bouh.zombieplague2.items.gun;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.entity.projectile.EntityFlare;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;

/**
 * 1.7.10 ru.BouH_.items.gun.ItemFlare: flare gun (ItemPistol subclass, 1 flare, candle speed 2.5,
 * smoke count 14, description without damage/distance lines). No onShootPost loudness in 1.7.10.
 */
public class ItemFlare extends ItemPistol {
    public ItemFlare(
            Properties properties,
            String name,
            String shootSound,
            String reloadSound,
            int ammo,
            int cdReload,
            int cdShoot,
            float recoilVertical,
            float recoilHorizontal,
            float inaccuracy,
            float inaccuracyInAim,
            float jamChance,
            boolean shouldDropShell,
            boolean isAutomatic,
            AAmmo ammoItem
    ) {
        super(properties, name, shootSound, reloadSound, ammo, cdReload, -1, cdShoot, -1, -1,
                recoilVertical, recoilHorizontal, inaccuracy, inaccuracyInAim, 0.0F, 0.0F,
                jamChance, shouldDropShell, isAutomatic, ammoItem);
    }

    @Override
    public void makeShot(Player player, float rotationPitch, float rotationYaw, boolean scoping) {
        float inaccuracy = scoping ? this.getInaccuracyInAim() : this.getInaccuracy();
        EntityFlare flare = new EntityFlare(player.level(), player, 2.5F, inaccuracy);
        player.level().addFreshEntity(flare);
    }

    @Override
    public int particleSmokeCount() {
        return 14;
    }

    @Override
    public List<String> weaponDescriptionText(ItemStack stack) {
        return GunDescriptions.launcher(this, stack);
    }
}
