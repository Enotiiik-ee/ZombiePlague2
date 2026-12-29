package ru.bouh.zombieplague2.items.gun;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.tracer.RegisterHit;
import ru.bouh.zombieplague2.items.gun.tracer.Tracer;
import ru.bouh.zombieplague2.items.gun.tracer.TracerHit;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/** The single-ray makeShot shared by ItemPistol, ItemRifle and ItemSniperRifle (identical 1.7.10 bodies). */
public final class GunShot {
    private GunShot() {
    }

    public static void single(AGunBase gun, Player player, float rotationPitch, float rotationYaw, boolean scoping) {
        float inaccuracy = (scoping ? gun.getInaccuracyInAim() : gun.getInaccuracy())
                * gun.inaccuracyModifier(player, player.getMainHandItem(), scoping);
        int damage = (int) (gun.getDamage() * gun.damageModifier(player, player.getMainHandItem()));
        int distance = (int) (gun.getMaxDistance() * gun.distanceModifier(player, player.getMainHandItem()));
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
                gun.getMaxDistance(),
                gun.getEffectiveDistance(),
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
