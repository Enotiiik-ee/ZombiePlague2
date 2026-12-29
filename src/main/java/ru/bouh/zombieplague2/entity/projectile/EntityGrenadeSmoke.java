package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.misc.ZpParticlePending;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.registry.ZpSounds;
import ru.bouh.zombieplague2.utils.PluginUtils;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 EntityGrenadeSmoke (ItemsZp.smoke_grenade): bounces for 50 ticks, then vents a grey
 * cloud (0.85 / 0.85 / 0.85, cloud scale 3.5), rises 0.15 per tick and disappears after
 * 500 ticks (or on fire). Plays the detonate sound every tick while active on the client.
 */
public class EntityGrenadeSmoke extends EntityThrowableZPBase {
    private boolean started;

    public EntityGrenadeSmoke(EntityType<? extends EntityGrenadeSmoke> type, Level level) {
        super(type, level);
    }

    public static EntityGrenadeSmoke create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityGrenadeSmoke grenade = new EntityGrenadeSmoke(ZpEntities.GRENADE_SMOKE.get(), level);
        grenade.initFromThrower(thrower, speed, inaccuracy);
        return grenade;
    }

    public boolean isStarted() {
        return this.started;
    }

    private void spawnCloud(double x, double y, double z, double vx, double vy, double vz) {
        ZpParticlePending.cloudRed = 0.85F;
        ZpParticlePending.cloudGreen = 0.85F;
        ZpParticlePending.cloudBlue = 0.85F;
        ZpParticlePending.cloudScale = 3.5F;
        this.level().addParticle(ZpParticles.COLORED_CLOUD.get(), x, y, z, vx, vy, vz);
    }

    private void spawnParticles() {
        for (int i = 0; i < 2; i++) {
            this.spawnCloud(this.getX() + this.random.nextFloat() * 6.0F - 3.0D,
                    this.getY() + 0.75F * i,
                    this.getZ() + this.random.nextFloat() * 6.0F - 3.0D,
                    this.random.nextFloat() * 0.3F - 0.15F, 0.15F, this.random.nextFloat() * 0.3F - 0.15F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isOnFire() || this.tickCount >= 500) {
            this.discard();
        }
        if (!this.started && this.tickCount >= 50) {
            if (PluginUtils.isInPrivate(this)) {
                this.discard();
            }
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, motion.y + 0.15F, motion.z);
            if (this.level().isClientSide) {
                SoundUtils.playClientSoundAt(this.getX(), this.getY(), this.getZ(), "zombieplague2:grenade_detonate",
                        1.5F, 0.8F / (this.random.nextFloat() * 0.2F + 0.4F));
            }
            this.started = true;
        }
        if (this.started && this.level().isClientSide) {
            this.spawnParticles();
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ZpSounds.GRENADE_DETONATE.get(),
                    SoundSource.NEUTRAL, 1.5F, 0.8F / (this.random.nextFloat() * 0.2F + 0.4F));
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (entityHit != null) {
            ThrowableBounce.bounceOnEntity(this);
        } else if (blockHit != null) {
            ThrowableBounce.bounce(this, blockHit);
        }
    }
}
