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
 * 1.7.10 EntityCustomRocket: custom launcher rocket (speed 1.8, gravity 0.05, charge 60 ticks,
 * explosion radius 4 without fire). Used by the custom rocket launcher ammo.
 */
public class EntityCustomRocket extends EntityRocketZPBase {
    public EntityCustomRocket(EntityType<? extends EntityCustomRocket> type, Level level) {
        super(type, level);
    }

    public EntityCustomRocket(Level level, double x, double y, double z) {
        super(ZpEntities.CUSTOM_ROCKET.get(), level);
        this.setPos(x, y, z);
    }

    public EntityCustomRocket(Level level, LivingEntity thrower, float inaccuracy) {
        super(ZpEntities.CUSTOM_ROCKET.get(), level);
        this.initFromThrower(thrower, 1.8F, inaccuracy);
    }

    public void spawnParticles() {
        float multiplier = Math.min((float) (this.chargingTicks() + 15 - this.tickCount) / this.chargingTicks(), 1.0F);
        int flameCount = (int) (12.0F * multiplier) + 1;
        float flameScale = 2.0F * multiplier + 0.25F;
        Vec3 motion = this.getDeltaMovement();
        double px = this.getX() - motion.x * 3.0;
        double py = this.getY() - motion.y * 3.0;
        double pz = this.getZ() - motion.z * 3.0;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale = 1.2F;
        for (int i = 0; i < 4; i++) {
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
                this.getY() + this.getBbHeight() / 16.0F, this.getZ(), 4.0F, false, true, false);
        this.discard();
    }

    @Override
    protected float getGravityVelocity() {
        return 0.05F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.spawnParticles();
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 60;
    }
}
