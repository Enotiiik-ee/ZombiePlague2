package ru.bouh.zombieplague2.entity.projectile;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * Shared reflection of the bouncing thrown items (1.7.10 EntityGrenade / EntityGrenadeGas /
 * EntityGrenadeSmoke / EntityTnt): the velocity part after the hit point is mirrored by the hit
 * face and scaled down (0.225 when fast enough, 0 when slow). A "zombieplague2:grenade_rico"
 * sound is played by the client at the hit position, and by the server only when the motion
 * was fast enough (the local client sound is enough for the thrower).
 */
final class ThrowableBounce {
    private ThrowableBounce() {
    }

    static void bounce(EntityThrowableZPBase entity, BlockHitResult blockHit) {
        Vec3 pos = entity.position();
        Vec3 mot = entity.getDeltaMovement();
        Vec3 hitVec = blockHit.getLocation();
        Vec3 preHit = hitVec.subtract(pos);
        Vec3 postHit = mot.subtract(preHit);
        switch (blockHit.getDirection()) {
            case DOWN, UP -> postHit = new Vec3(postHit.x, -postHit.y, postHit.z);
            case NORTH, SOUTH -> postHit = new Vec3(postHit.x, postHit.y, -postHit.z);
            case WEST, EAST -> postHit = new Vec3(-postHit.x, postHit.y, postHit.z);
            default -> {
            }
        }
        double motLen = mot.length();
        double lambda = Math.abs(mot.lengthSqr()) < 1.0E-9 ? 1.0 : postHit.length() / motLen;
        double motLenSq = mot.lengthSqr();
        postHit = postHit.scale(motLenSq > 0.1 ? 0.225 : 0.0);
        if (motLenSq > 0.01) {
            // 1.7.10 Entity#playSound("zombieplague2:grenade_rico", 0.5F, 0.8F / (rnd * 0.2F + 0.4F))
            SoundUtils.playClientSoundAt(entity.getX(), entity.getY(), entity.getZ(), "zombieplague2:grenade_rico",
                    0.5F, 0.8F / (entity.level().getRandom().nextFloat() * 0.2F + 0.4F));
        }
        entity.setDeltaMovement(postHit.x / lambda, postHit.y / lambda, postHit.z / lambda);
    }

    /** 1.7.10 entity hit branch: after 5 air ticks bounce back slightly and play the rico sound. */
    static void bounceOnEntity(EntityThrowableZPBase entity) {
        if (entity.tickCount >= 5) {
            if (entity.level().isClientSide) {
                SoundUtils.playClientSoundAt(entity.getX(), entity.getY(), entity.getZ(), "zombieplague2:grenade_rico",
                        0.5F, 0.8F / (entity.level().getRandom().nextFloat() * 0.2F + 0.4F));
            }
            Vec3 mot = entity.getDeltaMovement();
            entity.setDeltaMovement(mot.x * -0.1, mot.y * 0.1, mot.z * -0.1);
        }
    }
}

