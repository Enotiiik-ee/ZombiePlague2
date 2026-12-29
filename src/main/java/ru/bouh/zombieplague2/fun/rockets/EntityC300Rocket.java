package ru.bouh.zombieplague2.fun.rockets;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDefenceRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 ru.BouH_.fun.rockets.EntityC300Rocket: S-300 interceptor (speed 3.9, charge 120 ticks,
 * gravity 0.05, explosion radius 4). Launched by the S-300 block (TileC300Block) or a dispenser;
 * if it has no target yet it homes on the first enemy rocket within 86 x 256 x 86.
 */
public class EntityC300Rocket extends EntityDefenceRocketZp {
    public static final Set<Class<? extends EntityDetectableRocketZp>> rockets = new HashSet<>();

    public EntityC300Rocket(EntityType<? extends EntityC300Rocket> type, Level level) {
        super(type, level);
    }

    public static EntityC300Rocket create(Level level, double x, double y, double z) {
        EntityC300Rocket rocket = new EntityC300Rocket(ZpEntities.C300_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 4.0F, false, false, false);
        this.discard();
    }

    public void spawnParticles() {
        // 1.7.10: flameCount 14, flameScale 3.0, clouds scale 1.5, velocity factor 0.4
        RocketFx.clouds(this, 1.5F);
        RocketFx.flames(this, 14, 3.0F, 0.4F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.rocketToDestroy != null) {
            if (this.seekPunishment == 0) {
                if (!this.rocketToDestroy.isRemoved() && this.isCharging) {
                    if (this.distanceTo(this.rocketToDestroy) <= 2.0F) {
                        this.rocketToDestroy.onImpact(null, null);
                        this.onImpact(null, null);
                    }
                    this.aimAt(this.rocketToDestroy.getX(), this.rocketToDestroy.getY(), this.rocketToDestroy.getZ(), 3.9F);
                } else if (this.tickCount >= 40) {
                    this.onImpact(null, null);
                }
            } else if (this.seekPunishment-- == 1) {
                this.onImpact(null, null);
            }
        } else {
            this.rocketToDestroy = this.seekForEnemy();
        }
        if (this.level().isClientSide) {
            this.spawnParticles();
            this.playSound();
        }
    }

    private EntityDetectableRocketZp seekForEnemy() {
        List<EntityDetectableRocketZp> list = this.level().getEntitiesOfClass(EntityDetectableRocketZp.class,
                this.getBoundingBox().inflate(86.0, 256.0, 86.0));
        for (EntityDetectableRocketZp rocketDetectable : list) {
            if (!this.equals(rocketDetectable.getOwner()) && rocketDetectable.canBeDetected()) {
                rocketDetectable.setDetected(this);
                return rocketDetectable;
            }
        }
        return null;
    }

    @Override
    public int getFinalPunishment() {
        return 61;
    }

    @Override
    public int chargingTicks() {
        return 120;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.05F;
    }

    static {
        rockets.add(EntityX101Rocket.class);
        rockets.add(EntityKalibrRocket.class);
        rockets.add(EntityKalibrGuidedRocket.class);
        rockets.add(EntityIskanderRocket.class);
        rockets.add(EntityOvodRocket.class);
        rockets.add(EntityBastionRocket.class);
        rockets.add(EntityGeran2.class);
    }
}
