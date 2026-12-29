package ru.bouh.zombieplague2.items.gun;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.tracer.RegisterHit;
import ru.bouh.zombieplague2.items.gun.tracer.Tracer;
import ru.bouh.zombieplague2.items.gun.tracer.TracerHit;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/** 1.7.10 ru.BouH_.items.gun.ItemShotgun: ten tracer rays per shot, magazine reload. */
public class ItemShotgun extends AGunBase {
    public ItemShotgun(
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
        float inaccuracy = scoping ? this.getInaccuracyInAim() : this.getInaccuracy();
        int damage = (int) (this.getDamage() * this.damageModifier(player, player.getMainHandItem()));
        int distance = (int) (this.getMaxDistance() * this.distanceModifier(player, player.getMainHandItem()));
        for (int i = 0; i < 10; i++) {
            TracerHit trace = Tracer.trace(
                    player.level(),
                    new Vec3(player.getX(), player.getY() + player.getEyeHeight(), player.getZ()),
                    rotationPitch,
                    rotationYaw,
                    inaccuracy,
                    distance,
                    player,
                    PlayerMiscData.getPlayerData(player).getPing()
            );
            RegisterHit.registerHit(
                    player,
                    this.getMaxDistance(),
                    this.getEffectiveDistance(),
                    trace.blockX,
                    trace.blockY,
                    trace.blockZ,
                    trace.hitVec.x,
                    trace.hitVec.y,
                    trace.hitVec.z,
                    trace.side,
                    trace.entity,
                    damage
            );
        }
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
        return super.particleSmokeCount() * 10;
    }

    @Override
    public List<String> weaponDescriptionText(ItemStack stack) {
        return GunDescriptions.standard(this, stack, 10, String.valueOf(this.getCdReload() / 20.0F));
    }

    @Override
    public void onShootPost(ItemStack stack, Player player) {
        if (!player.level().isClientSide && !this.isSilenced(stack)) {
            PlayerMiscData.getPlayerData(player).addPlayerLoudness((int) this.getShootVolume(stack));
        }
    }
}
