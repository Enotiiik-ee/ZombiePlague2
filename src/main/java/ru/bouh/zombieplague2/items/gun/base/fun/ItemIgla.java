package ru.bouh.zombieplague2.items.gun.base.fun;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import ru.bouh.zombieplague2.fun.rockets.EntityIglaRocket;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.items.gun.GunDescriptions;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.network.GunMessages;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/**
 * 1.7.10 ru.BouH_.items.gun.base.fun.ItemIgla: Igla MANPADS launcher (ALauncherBase). Locks onto
 * air targets (EntityDetectableRocketZp within 256 blocks, 32 expand) only if the rocket class is
 * listed in EntityIglaRocket.rockets (1.7.10 condition kept as is); info via PacketIglaInfoC.
 */
public class ItemIgla extends ALauncherBase {
    public ItemIgla(Properties properties, String name, String shootSound, String reloadSound,
                    int ammo, int cdReload, int cdShoot, float recoilVertical, float recoilHorizontal,
                    float inaccuracy, float inaccuracyInAim, float jamChance,
                    boolean shouldDropShell, boolean isAutomatic, AAmmo ammoItem) {
        super(properties, name, shootSound, reloadSound, ammo, cdReload, cdShoot, recoilVertical, recoilHorizontal,
                inaccuracy, inaccuracyInAim, jamChance, shouldDropShell, isAutomatic, ammoItem);
    }

    @Override
    public void rocket(Player player, Entity target) {
        EntityIglaRocket rocket = new EntityIglaRocket(player.level(), player, 0.0F);
        player.level().addFreshEntity(rocket);
        rocket.setInfo(target);
        if (player instanceof ServerPlayer serverPlayer) {
            GunMessages.broadcastIglaInfo(serverPlayer, rocket.getId(), target.getId());
        }
    }

    @Override
    @Nullable
    public Entity chooseTarget() {
        Entity entity = DistExecutor.unsafeCallWhenOn(Dist.CLIENT,
                () -> () -> ru.bouh.zombieplague2.client.ZpClientGunFx.pickMouseOver(EntityDetectableRocketZp.class, 1.0F, 256.0, 32.0F));
        return entity != null && !EntityIglaRocket.rockets.contains(entity.getClass()) ? null : entity;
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
        return GunDescriptions.launcherSmall(this, stack);
    }

    @Override
    public void onShootPost(ItemStack stack, Player player) {
        if (!player.level().isClientSide && !this.isSilenced(stack)) {
            PlayerMiscData.getPlayerData(player).addPlayerLoudness((int) this.getShootVolume(stack));
        }
    }
}
