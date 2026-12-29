package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityUraganRocket: Uragan rocket artillery (explosion 5 with fire, charge 20, gravity
 * 0.04); trail: clouds 1.0, flames 8*multiplier+1 at 3.5*multiplier+0.5, factor 0.3.
 */
public class EntityUraganRocket extends EntityDetectableRocketZp {
    public EntityUraganRocket(EntityType<? extends EntityUraganRocket> type, Level level) {
        super(type, level);
    }

    public static EntityUraganRocket create(Level level, double x, double y, double z) {
        EntityUraganRocket rocket = new EntityUraganRocket(ZpEntities.URAGAN_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 5.0F, true, true, false);
        this.discard();
    }

    public void spawnParticles() {
        float multiplier = Math.min((float) (this.chargingTicks() + 15 - this.tickCount) / this.chargingTicks(), 1.0F);
        int flameCount = (int) (8.0F * multiplier) + 1;
        float flameScale = 3.5F * multiplier + 0.5F;
        RocketFx.clouds(this, 1.0F);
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
        return 0.04F;
    }
}
