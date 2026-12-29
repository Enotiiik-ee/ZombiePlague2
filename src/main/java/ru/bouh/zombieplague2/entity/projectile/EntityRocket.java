package ru.bouh.zombieplague2.entity.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityRocket: rpg28 rocket (speed 3.2, gravity 0.02, chardge 20 ticks, explosion radius 6
 * with fire). Client trail: grey cloud behind plus flame particles for chargingTicks + 15 ticks.
 * Approximation: the flame/cloud use the port's grey cloud particle and vanilla FLAME.
 */
public class EntityRocket extends EntityRocketZPBase {
    public EntityRocket(EntityType<? extends EntityRocket> type, Level level) {
        super(type, level);
    }

    public EntityRocket(Level level, LivingEntity thrower, float inaccuracy) {
        super(ZpEntities.ROCKET.get(), level);
        this.initFromThrower(thrower, 3.2F, inaccuracy);
    }

    public void spawnParticles() {
        float multiplier = Math.min((float) (this.chargingTicks() + 15 - this.tickCount) / this.chargingTicks(), 1.0F);
        int flameCount = (int) (10.0F * multiplier) + 1;
        float flameScale = 3.0F * multiplier + 0.25F;
        Vec3 motion = this.getDeltaMovement();
        double px = this.getX() - motion.x * 3.0;
        double py = this.getY() - motion.y * 3.0;
        double pz = this.getZ() - motion.z * 3.0;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale = 1.2F;
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(ZpParticles.COLORED_CLOUD.get(), px, py, pz,
                    -motion.x * 0.3F, -motion.y * 0.3F, -motion.z * 0.3F);
        }
        ru.bouh.zombieplague2.misc.ZpParticlePending.flameScale = flameScale;
        for (int i = 0; i < flameCount; i++) {
            this.level().addParticle(ZpParticles.ZP_FLAME.get(),
                    this.getX() - motion.x, this.getY() - motion.y, this.getZ() - motion.z,
                    -motion.x * 0.2F, -motion.y * 0.2F, -motion.z * 0.2F);
        }
    }

    @Override
    protected void explode() {
        Player player = this.getThrower() instanceof Player p ? p : null;
        ExplosionUtils.makeExplosion(this.level(), player, this, this.getX(),
                this.getY() + this.getBbHeight() / 16.0F, this.getZ(), 6.0F, true, true, false);
        this.discard();
    }

    @Override
    protected float getGravityVelocity() {
        return 0.02F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.tickCount < this.chargingTicks() + 15) {
                this.spawnParticles();
            }
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 20;
    }
}
