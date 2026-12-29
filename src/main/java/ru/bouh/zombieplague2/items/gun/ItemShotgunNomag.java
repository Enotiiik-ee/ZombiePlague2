package ru.bouh.zombieplague2.items.gun;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.items.gun.ItemShotgunNomag: shotgun without a magazine, reloads one shell per
 * cycle with the additional "shotgun_r" sound. Sound playback and ClientGunEvent flag are client subbatch.
 */
public class ItemShotgunNomag extends ItemShotgun {
    protected String reloadSound2;

    public ItemShotgunNomag(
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
        this.setAdditionalReloadSound("shotgun_r");
    }

    @Override
    public boolean makeReload(ItemStack stack, Player player, boolean unReloading) {
        CompoundTag gunTag = getGunTag(stack);
        if (!gunTag.getBoolean("isJammed")) {
            if (unReloading) {
                if (gunTag.getInt("ammo") > 0) {
                    if (!player.getInventory().add(new ItemStack(this.getAmmo()))) {
                        player.drop(new ItemStack(this.getAmmo()), false);
                    }
                    gunTag.putInt("ammo", gunTag.getInt("ammo") - 1);
                    player.getPersistentData().putInt("cdReload",
                            gunTag.getInt("ammo") == 0 ? 10 : this.getCdReload());
                    this.playReloadSound2(player);
                    return false;
                }
            } else if (gunTag.getInt("ammo") < this.getMaxAmmo()
                    && (player.isCreative() || this.consumeInventoryItem(player, this.getAmmo()))) {
                gunTag.putInt("ammo", gunTag.getInt("ammo") + 1);
                player.getPersistentData().putInt("cdReload",
                        gunTag.getInt("ammo") == this.getMaxAmmo() ? 10 : this.getCdReload());
                this.playReloadSound2(player);
                return false;
            }
        }
        return true;
    }

    protected void setAdditionalReloadSound(String sound) {
        this.reloadSound2 = sound;
    }

    /** 1.7.10: SoundUtils.playSound(player, "zombieplague2:" + reloadSound2, 2.5F, getScaledPitch(player)). */
    public void playReloadSound2(Player player) {
        SoundUtils.playSound(player, "zombieplague2:" + this.reloadSound2, 2.5F, this.getScaledPitch(player));
    }

    @Override
    public void onReloadPre(ItemStack stack, Player player) {
        // 1.7.10: client local player sets ClientGunEvent.instance.isDown = true — client subbatch.
    }

    @Override
    public boolean canInterruptReloading(Player player, ItemStack stack) {
        return this.isInReloadingAnim(player) && !getGunTag(stack).getBoolean("isJammed");
    }

    @Override
    public List<String> weaponDescriptionText(ItemStack stack) {
        return GunDescriptions.standard(this, stack, 10, this.getCdReload() / 20.0F + " x " + this.getMaxAmmo());
    }

    @Override
    public void onReloadPost(ItemStack stack, Player player) {
        SoundUtils.playSound(player, "zombieplague2:shotgun_r2", 2.5F, this.getScaledPitch(player));
    }
}
