package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityKatyushaRocket: Katyusha rocket (explosion 3 with fire, charge 14, gravity 0.025);
 * trail as Grad (clouds 0.8, flames 8*multiplier+1 at 2.5*multiplier+0.25).
 */
public class EntityKatyushaRocket extends EntityDetectableRocketZp {
    public EntityKatyushaRocket(EntityType<? extends EntityKatyushaRocket> type, Level level) {
        super(type, level);
    }

    public static EntityKatyushaRocket create(Level level, double x, double y, double z) {
        EntityKatyushaRocket rocket = new EntityKatyushaRocket(ZpEntities.KATYUSHA_ROCKET.get(), level);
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
        return 14;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.025F;
    }
}
