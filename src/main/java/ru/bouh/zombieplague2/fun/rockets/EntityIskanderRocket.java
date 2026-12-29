package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityIskanderRocket: Iskander ballistic missile (explosion 32 with fire, charge 60,
 * gravity 0.1). While charging: after tick 20 the vertical speed is damped by *0.95; from tick
 * 180 it pulls down by 0.1 per tick until motionY reaches -0.5. Trail only while charging:
 * clouds 1.8, flames (int)(10 * (charge - tick) / charge) + 1 at 7.5 * mult + 0.5, factor 0.6.
 */
public class EntityIskanderRocket extends EntityDetectableRocketZp {
    public EntityIskanderRocket(EntityType<? extends EntityIskanderRocket> type, Level level) {
        super(type, level);
    }

    public static EntityIskanderRocket create(Level level, double x, double y, double z) {
        EntityIskanderRocket rocket = new EntityIskanderRocket(ZpEntities.ISKANDER_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 32.0F, true, true, false);
        this.discard();
    }

    public void spawnParticles() {
        float multiplier = Math.min((float) (this.chargingTicks() - this.tickCount) / this.chargingTicks(), 1.0F);
        int flameCount = (int) (10.0F * multiplier) + 1;
        float flameScale = 7.5F * multiplier + 0.5F;
        RocketFx.clouds(this, 1.8F);
        RocketFx.flames(this, flameCount, flameScale, 0.6F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isCharging) {
            Vec3 motion = this.getDeltaMovement();
            if (this.tickCount >= 180) {
                if (motion.y > -0.5) {
                    this.setDeltaMovement(motion.x, motion.y - 0.1, motion.z);
                }
            } else if (this.tickCount > 20) {
                this.setDeltaMovement(motion.x, motion.y * 0.95, motion.z);
            }
        }
        if (this.level().isClientSide) {
            if (this.isCharging) {
                this.spawnParticles();
            }
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 60;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.1F;
    }
}
