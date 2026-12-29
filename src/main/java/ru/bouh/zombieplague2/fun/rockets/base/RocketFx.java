package ru.bouh.zombieplague2.fun.rockets.base;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.misc.ZpParticlePending;
import ru.bouh.zombieplague2.registry.ZpParticles;

/**
 * 1.7.10 rocket trails: two grey EntityParticleColoredCloud behind the rocket and N
 * EntityParticleFlame at its tail (the port's ColoredCloud/Flame particles read their colour
 * and scale from ZpParticlePending).
 */
public final class RocketFx {
    private RocketFx() {
    }

    /** Grey cloud pair: position - motion * 2, velocity - motion * 0.2, colour 0.85, given scale. */
    public static void clouds(Entity rocket, float scale) {
        Vec3 motion = rocket.getDeltaMovement();
        ZpParticlePending.cloudRed = 0.85F;
        ZpParticlePending.cloudGreen = 0.85F;
        ZpParticlePending.cloudBlue = 0.85F;
        ZpParticlePending.cloudScale = scale;
        for (int i = 0; i < 2; i++) {
            rocket.level().addParticle(ZpParticles.COLORED_CLOUD.get(),
                    rocket.getX() - motion.x * 2.0, rocket.getY() - motion.y * 2.0, rocket.getZ() - motion.z * 2.0,
                    -motion.x * 0.2F, -motion.y * 0.2F, -motion.z * 0.2F);
        }
    }

    /** Flames at position - motion with velocity - motion * factor and the given scale. */
    public static void flames(Entity rocket, int count, float scale, float factor) {
        Vec3 motion = rocket.getDeltaMovement();
        ZpParticlePending.flameScale = scale;
        for (int i = 0; i < count; i++) {
            rocket.level().addParticle(ZpParticles.ZP_FLAME.get(),
                    rocket.getX() - motion.x, rocket.getY() - motion.y, rocket.getZ() - motion.z,
                    -motion.x * factor, -motion.y * factor, -motion.z * factor);
        }
    }
}
