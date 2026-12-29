package ru.bouh.zombieplague2.items.gun.base.fun;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.network.GunMessages;
import ru.bouh.zombieplague2.network.ZpNetwork;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.items.gun.base.fun.ALauncherBase: rocket / grenade launcher base (GunType.RPG,
 * one projectile per shot, target selection on the client). Used by rpg28, javelin, igla, m79, flare.
 * Notes: auto reload follows Main.settingsZp.autoReload (ZpSettings.autoReload). The client shot
 * request travels as PacketShootingLauncher (target entity id) and is replayed to other clients as
 * PacketShootingLauncherC (player id).
 */
public abstract class ALauncherBase extends AGunBase {
    protected ALauncherBase(Properties properties, String name, String shootSound, String reloadSound,
                            int ammo, int cdReload, int cdShoot, float recoilVertical, float recoilHorizontal,
                            float inaccuracy, float inaccuracyInAim, float jamChance,
                            boolean shouldDropShell, boolean isAutomatic, AAmmo ammoItem) {
        super(properties, name, shootSound, reloadSound, GunType.RPG, ammo, cdReload, -1, cdShoot, -1, -1,
                recoilVertical, recoilHorizontal, inaccuracy, inaccuracyInAim, 0.0F, 0.0F,
                jamChance, shouldDropShell, isAutomatic, ammoItem);
    }

    @Override
    public void shootPacket(ItemStack stack, Player player) {
        if (this.isReadyToShoot(stack, player)) {
            if (ru.bouh.zombieplague2.options.ZpSettings.autoReload
                    && !this.canShoot(stack, player) && this.canStartReloading(player, stack, false)) {
                ZpNetwork.CHANNEL.sendToServer(new GunMessages.Reloading(false));
                this.reloadStart(stack, player, false);
                return;
            }
            Entity target = this.chooseTarget();
            if (target != null) {
                ZpNetwork.CHANNEL.sendToServer(new GunMessages.ShootingLauncher(target.getId()));
            }
            this.shoot2(player, stack, null);
        }
    }

    @Override
    public void makeShot(Player player, float rotationPitch, float rotationYaw, boolean scoping) {
    }

    @Override
    public boolean canShoot(ItemStack stack, Player player) {
        return player.level().isClientSide && this.chooseTarget() == null ? false : super.canShoot(stack, player);
    }

    /** 1.7.10 shoot2: both sides run this; the server spawns the rocket at the chosen target. */
    public void shoot2(Player player, ItemStack stack, @Nullable Entity target) {
        Level world = player.level();
        if (this.canShoot(stack, player)) {
            this.onShootPre(stack, player);
            int i = 3;
            if (world.isClientSide && player.isLocalPlayer()) {
                i = 2;
            }
            player.getPersistentData().putInt("cdFlash", i);
            player.getPersistentData().putInt("cdShoot", this.getCdShoot());
            CompoundTag gunTag = getGunTag(stack);
            gunTag.putInt("ammo", 0);
            if (!world.isClientSide) {
                if (target != null) {
                    this.rocket(player, target);
                }
                if (!player.isCreative() && !ZpGameRules.doWeaponUnbreakable(world)) {
                    stack.hurtAndBreak(1, player, ignored -> {
                    });
                    if (stack.isEmpty()) {
                        player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    }
                }
                if (world.random.nextFloat() <= stack.getDamageValue() * this.jamChanceMultiplier * 1.25E-6F) {
                    gunTag.putBoolean("isJammed", true);
                }
            } else {
                this.playShootSound(stack, player);
                if (player.isLocalPlayer()) {
                    this.addRecoil(this.getRecoilHorizontal(), this.getRecoilVertical());
                }
                this.gunFX(stack, player, this.shouldDropShell);
            }
        } else {
            if (world.isClientSide) {
                // 1.7.10: autoReload when the launcher is not jammed and can reload.
                if (ru.bouh.zombieplague2.options.ZpSettings.autoReload
                        && !getGunTag(stack).getBoolean("isJammed") && this.canStartReloading(player, stack, false)) {
                    ZpNetwork.CHANNEL.sendToServer(new GunMessages.Reloading(false));
                    this.reloadStart(stack, player, false);
                    return;
                }
                if (player.isLocalPlayer()) {
                    SoundUtils.playClientSound(player, "zombieplague2:holster", 2.5F, this.getScaledPitch(player));
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> ru.bouh.zombieplague2.client.ZpGunRenderState.addRecoilAnimation(0.5F));
                }
            }
            player.getPersistentData().putInt("cdShoot", 5);
        }
        this.onShootPost(stack, player);
    }

    public abstract void rocket(Player player, Entity target);

    @Nullable
    public abstract Entity chooseTarget();
}
