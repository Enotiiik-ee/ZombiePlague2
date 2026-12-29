package ru.bouh.zombieplague2.items.gun;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/** 1.7.10 ru.BouH_.items.gun.ItemSniperRifle: sniper rifle (GunType.RIFLE), one tracer ray per shot. */
public class ItemSniperRifle extends AGunBase {
    public ItemSniperRifle(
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
        super(properties, name, shootSound, reloadSound, AGunBase.GunType.RIFLE, ammo, cdReload, damage, cdShoot,
                maxDistance, effectiveDistance, recoilVertical, recoilHorizontal, inaccuracy, inaccuracyInAim,
                addInaccuracyStep, maxAddInaccuracy, jamChance, shouldDropShell, isAutomatic, ammoItem);
    }

    @Override
    public void makeShot(Player player, float rotationPitch, float rotationYaw, boolean scoping) {
        GunShot.single(this, player, rotationPitch, rotationYaw, scoping);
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
    public List<String> weaponDescriptionText(ItemStack stack) {
        return GunDescriptions.standard(this, stack, 1, String.valueOf(this.getCdReload() / 20.0F));
    }

    @Override
    public void onShootPost(ItemStack stack, Player player) {
        if (!player.level().isClientSide && !this.isSilenced(stack)) {
            PlayerMiscData.getPlayerData(player).addPlayerLoudness((int) this.getShootVolume(stack));
        }
    }
}
