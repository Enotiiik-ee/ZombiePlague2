package ru.bouh.zombieplague2.gameplay;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.player.skills.Skill;
import ru.bouh.zombieplague2.player.skills.SkillPoints;

/**
 * 1.7.10 ru.BouH_.items.gun.events.GunLivingEvent (PlayerTickEvent, Phase.START, both sides):
 * decays the gun inaccuracy / its timer, counts down cdReload/cdShoot/cdUse/cdFlash, and drives
 * the reload cycle (reload/reloadFinish) including the interrupt flag.
 * Client-side EntityPlayerSP checks are expressed with Player#isLocalPlayer.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpGunEvents {
    private ZpGunEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Player player = event.player;
        ItemStack stack = player.getMainHandItem();
        PlayerMiscData playerMiscData = PlayerMiscData.getPlayerData(player);
        CompoundTag data = player.getPersistentData();
        if (data.getInt("cdShoot") == 0) {
            if (playerMiscData.getGunInaccuracyTimer() > 0.0F) {
                playerMiscData.setGunInaccuracyTimer(playerMiscData.getGunInaccuracyTimer() - 1.0F);
            } else if (playerMiscData.getGunInaccuracy() > 0.0F) {
                playerMiscData.setGunInaccuracy(Math.max(
                        playerMiscData.getGunInaccuracy()
                                - (0.125F + ru.bouh.zombieplague2.player.skills.SkillManager.instance.getSkillPoints(
                                        ru.bouh.zombieplague2.player.skills.SkillManager.instance.gunSmith, player) * 0.0075F),
                        0.0F));
            }
        }

        if (!stack.isEmpty() && stack.hasTag() && stack.getItem() instanceof AGunBase gun
                && AGunBase.getGunTag(stack).getBoolean("isEquipped")) {
            if (data.getInt("cdReload") > 0) {
                data.putInt("cdReload", data.getInt("cdReload") - 1);
            }
            if (!player.level().isClientSide && data.getInt("cdShoot") > 0) {
                data.putInt("cdShoot", data.getInt("cdShoot") - 1);
            }
            if (data.getInt("cdUse") > 0) {
                data.putInt("cdUse", data.getInt("cdUse") - 1);
            }
            if (data.getInt("cdFlash") > 0) {
                data.putInt("cdFlash", data.getInt("cdFlash") - 1);
            }
            if (gun.isInReloadingAnim(player)) {
                boolean flag = data.getBoolean("interruptReloading");
                int ammo = AGunBase.getGunTag(stack).getInt("ammo");
                if (flag && (ammo == 0 || ammo == gun.getMaxAmmo())) {
                    flag = false;
                }
                if (data.getInt("cdReload") > gun.getCdReload() / 2 || !flag) {
                    if (data.getInt("cdReload") == 0 && gun.reload(stack, player, gun.isInUnReloading(player))) {
                        if (player.level().isClientSide) {
                            if (player.isLocalPlayer()) {
                                gun.reloadFinish(stack, player, true);
                            }
                        } else {
                            gun.reloadFinish(stack, player, true);
                        }
                    }
                } else if (player.level().isClientSide) {
                    if (player.isLocalPlayer()) {
                        gun.reloadFinish(stack, player, true);
                    }
                } else {
                    gun.reloadFinish(stack, player, true);
                }
            }
        } else if (player.level().isClientSide) {
            if (player.isLocalPlayer()) {
                AGunBase.resetPartiallyGun(player);
            }
        } else {
            AGunBase.resetPartiallyGun(player);
        }
    }
}
