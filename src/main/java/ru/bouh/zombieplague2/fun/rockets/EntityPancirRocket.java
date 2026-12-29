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
 * 1.7.10 ru.BouH_.fun.rockets.EntityPancirRocket: Pantsir-S interceptor (speed 3.6, charge
 * 100 ticks, gravity 0.05, explosion radius 2). Launched by the Pantsir block (TilePancirBlock)
 * or a dispenser; homes on the first enemy rocket within 86 x 256 x 86.
 */
public class EntityPancirRocket extends EntityDefenceRocketZp {
    public static final Set<Class<? extends EntityDetectableRocketZp>> rockets = new HashSet<>();

    public EntityPancirRocket(EntityType<? extends EntityPancirRocket> type, Level level) {
        super(type, level);
    }

    public static EntityPancirRocket create(Level level, double x, double y, double z) {
        EntityPancirRocket rocket = new EntityPancirRocket(ZpEntities.PANCIR_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 2.0F, false, false, false);
        this.discard();
    }

    public void spawnParticles() {
        RocketFx.clouds(this, 1.5F);
        RocketFx.flames(this, 10, 2.0F, 0.4F);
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
                    this.aimAt(this.rocketToDestroy.getX(), this.rocketToDestroy.getY(), this.rocketToDestroy.getZ(), 3.6F);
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
            if (!rocketDetectable.getOwner().equals(this.getOwner()) && rocketDetectable.canBeDetected()) {
                rocketDetectable.setDetected(this);
                return rocketDetectable;
            }
        }
        return null;
    }

    @Override
    public int getFinalPunishment() {
        return 81;
    }

    @Override
    public int chargingTicks() {
        return 100;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.05F;
    }

    static {
        rockets.add(EntityR27Rocket.class);
        rockets.add(EntityGradRocket.class);
        rockets.add(EntityOvodRocket.class);
        rockets.add(EntityUraganRocket.class);
        rockets.add(EntityBastionRocket.class);
        rockets.add(EntityJavelinRocket.class);
        rockets.add(EntityGeran2.class);
        rockets.add(EntitySolncepekRocket.class);
    }
}
