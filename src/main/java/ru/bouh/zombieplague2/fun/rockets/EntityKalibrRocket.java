package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityKalibrRocket: cruise missile shell (explosion 13.5 with fire, charge 100, gravity
 * 0.15); while charging after 50 ticks the vertical speed is damped by *0.75 each tick.
 * Trail: clouds 1.5, 12 flames scale 5.0, factor 0.4 — every tick.
 */
public class EntityKalibrRocket extends EntityDetectableRocketZp {
    public EntityKalibrRocket(EntityType<? extends EntityKalibrRocket> type, Level level) {
        super(type, level);
    }

    public static EntityKalibrRocket create(Level level, double x, double y, double z) {
        EntityKalibrRocket rocket = new EntityKalibrRocket(ZpEntities.KALIBR_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 13.5F, true, true, false);
        this.discard();
    }

    public void spawnParticles() {
        RocketFx.clouds(this, 1.5F);
        RocketFx.flames(this, 12, 5.0F, 0.4F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isCharging && this.tickCount >= 50) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, motion.y * 0.75, motion.z);
        }
        if (this.level().isClientSide) {
            this.spawnParticles();
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 100;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.15F;
    }
}
