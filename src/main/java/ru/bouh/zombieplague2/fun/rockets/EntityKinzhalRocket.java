package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityKinzhalRocket: Kh-47M2 Kinzhal (explosion 12 with fire, charge 200, gravity 0.2).
 * While charging: after tick 20 the vertical speed is damped by *0.98; from tick 80 the rocket
 * accelerates downward by 0.2 per tick until motionY reaches -6. Trail: clouds 1.5, 16 flames
 * scale 6.0, factor 0.6.
 */
public class EntityKinzhalRocket extends EntityDetectableRocketZp {
    public EntityKinzhalRocket(EntityType<? extends EntityKinzhalRocket> type, Level level) {
        super(type, level);
    }

    public static EntityKinzhalRocket create(Level level, double x, double y, double z) {
        EntityKinzhalRocket rocket = new EntityKinzhalRocket(ZpEntities.KINZHAL_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 12.0F, true, true, false);
        this.discard();
    }

    public void spawnParticles() {
        RocketFx.clouds(this, 1.5F);
        RocketFx.flames(this, 16, 6.0F, 0.6F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isCharging) {
            Vec3 motion = this.getDeltaMovement();
            if (this.tickCount >= 80) {
                if (motion.y > -6.0) {
                    this.setDeltaMovement(motion.x, motion.y - 0.2, motion.z);
                }
            } else if (this.tickCount > 20) {
                this.setDeltaMovement(motion.x, motion.y * 0.98, motion.z);
            }
        }
        if (this.level().isClientSide) {
            this.spawnParticles();
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 200;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.2F;
    }
}
