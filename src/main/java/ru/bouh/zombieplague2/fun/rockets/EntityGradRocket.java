package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityGradRocket: Grad MLRS rocket (explosion 3 with fire, charge 20, gravity 0.02);
 * client trail: grey clouds scale 0.8, 8*multiplier+1 flames scale 2.5*multiplier+0.25,
 * velocity factor 0.3 while tickCount < charging + 15.
 */
public class EntityGradRocket extends EntityDetectableRocketZp {
    public EntityGradRocket(EntityType<? extends EntityGradRocket> type, Level level) {
        super(type, level);
    }

    public static EntityGradRocket create(Level level, double x, double y, double z) {
        EntityGradRocket rocket = new EntityGradRocket(ZpEntities.GRAD_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 3.0F, true, true, false);
        this.discard();
    }

    public void spawnParticles() {
        float multiplier = Math.min((float) (this.chargingTicks() + 15 - this.tickCount) / this.chargingTicks(), 1.0F);
        int flameCount = (int) (8.0F * multiplier) + 1;
        float flameScale = 2.5F * multiplier + 0.25F;
        RocketFx.clouds(this, 0.8F);
        RocketFx.flames(this, flameCount, flameScale, 0.3F);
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

    @Override
    protected float getGravityVelocity() {
        return 0.02F;
    }
}
