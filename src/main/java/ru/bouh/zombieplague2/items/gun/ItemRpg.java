package ru.bouh.zombieplague2.items.gun;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.entity.projectile.EntityRocket;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/**
 * 1.7.10 ru.BouH_.items.gun.ItemRpg: RPG-28 (GunType.RPG, fires EntityRocket, 1 rocket, smoke
 * count 14). The artillery achievement trigger (AchievementManager.artillery) is stage H.
 */
public class ItemRpg extends AGunBase {
    public ItemRpg(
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
        super(properties, name, shootSound, reloadSound, AGunBase.GunType.RPG, ammo, cdReload, -1, cdShoot, -1, -1,
                recoilVertical, recoilHorizontal, inaccuracy, inaccuracyInAim, 0.0F, 0.0F,
                jamChance, shouldDropShell, isAutomatic, ammoItem);
    }

    @Override
    public void makeShot(Player player, float rotationPitch, float rotationYaw, boolean scoping) {
        // 1.7.10: AchievementManager.instance.triggerAchievement(AchievementManager.instance.artillery, player).
        ru.bouh.zombieplague2.achievements.AchievementManager.instance.triggerAchievement(
                ru.bouh.zombieplague2.achievements.AchievementManager.instance.artillery, player);
        float inaccuracy = scoping ? this.getInaccuracyInAim() : this.getInaccuracy();
        EntityRocket rocket = new EntityRocket(player.level(), player, inaccuracy);
        player.level().addFreshEntity(rocket);
    }

    @Override
    public boolean makeReload(ItemStack stack, Player player, boolean unReloading) {
        CompoundTag gunTag = getGunTag(stack);
        if (!gunTag.getBoolean("isJammed")) {
            if (unReloading) {
                while (gunTag.getInt("ammo") > 0) {
                    if (!player.getInventory().add(new ItemStack(this.getAmmo())) && !player.level().isClientSide) {
                        player.drop(new ItemStack(this.getAmmo()), false);
                    }
                    gunTag.putInt("ammo", gunTag.getInt("ammo") - 1);
                }
            } else {
                while (gunTag.getInt("ammo") < this.getMaxAmmo()
                        && (player.isCreative() || this.consumeInventoryItem(player, this.getAmmo()))) {
                    gunTag.putInt("ammo", gunTag.getInt("ammo") + 1);
                }
            }
        }
        return true;
    }

    @Override
    public int particleSmokeCount() {
        return 14;
    }

    @Override
    public List<String> weaponDescriptionText(ItemStack stack) {
        return GunDescriptions.launcher(this, stack);
    }

    @Override
    public void onShootPost(ItemStack stack, Player player) {
        if (!player.level().isClientSide && !this.isSilenced(stack)) {
            PlayerMiscData.getPlayerData(player).addPlayerLoudness((int) this.getShootVolume(stack));
        }
    }
}
