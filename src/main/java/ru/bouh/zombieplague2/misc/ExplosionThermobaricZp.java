package ru.bouh.zombieplague2.misc;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 ExplosionThermobaricZp: thermobaric explosion (fire + smoke, ignites every damaged living
 * entity for 10 seconds). ParticleExplosionThermobaric packet is deferred to the client FX subbatch.
 */
public class ExplosionThermobaricZp extends ExplosionZp {
    public ExplosionThermobaricZp(Level level, @Nullable Entity exploder, double x, double y, double z, float size) {
        this(level, null, exploder, x, y, z, size);
    }

    public ExplosionThermobaricZp(Level level, @Nullable Player player, @Nullable Entity exploder,
                                  double x, double y, double z, float size) {
        super(level, player, exploder, x, y, z, size);
    }

    @Override
    protected void explosionEffect() {
        if (!this.level.isClientSide) {
            ru.bouh.zombieplague2.network.ParticleMessages.sendExplosion(this.level, this.x, this.y, this.z, this.size, true);
        }
    }

    @Override
    protected void postExplosion() {
        super.postExplosion();
        for (Entity entity : this.affectedEntities.keySet()) {
            if (entity instanceof LivingEntity) {
                entity.setSecondsOnFire(10);
            }
        }
    }
}
