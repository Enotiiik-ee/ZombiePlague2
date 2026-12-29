package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 EntityTnt (ItemsZp.tnt, stack 4): bounces for 60 ticks (explodes at once when thrown
 * by a zombie and hitting a block), then explodes with scale 3 (flaming, no block damage flag
 * kept from the 1.7.10 call makeExplosion(..., false, true, false)).
 */
public class EntityTnt extends EntityThrowableZPBase {
    public EntityTnt(EntityType<? extends EntityTnt> type, Level level) {
        super(type, level);
    }

    public static EntityTnt create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityTnt tnt = new EntityTnt(ZpEntities.TNT.get(), level);
        tnt.initFromThrower(thrower, speed, inaccuracy);
        return tnt;
    }

    private void explode() {
        Player player = this.getThrower() instanceof Player p ? p : null;
        ExplosionUtils.makeExplosion(this.level(), player, this, this.getX(), this.getY(), this.getZ(),
                3.0F, false, true, false);
        this.discard();
    }

    private void spawnParticles2() {
        for (int i = 0; i < 2; i++) {
            // 1.7.10 EntityParticleSpark + EntitySmokeFX at y + 0.25
            this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY() + 0.25D, this.getZ(),
                    0.0D, 0.4D, 0.0D);
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.25D, this.getZ(),
                    0.0D, 0.0D, 0.0D);
        }
        if (this.tickCount == 1 || this.tickCount % 20 == 0) {
            SoundUtils.playClientMovingSoundVanilla(this, SoundEvents.TNT_PRIMED, 3.0F, 1.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.spawnParticles2();
        }
        if (this.isOnFire() || this.tickCount >= 60) {
            this.explode();
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (entityHit != null) {
            ThrowableBounce.bounceOnEntity(this);
        } else if (blockHit != null) {
            if (this.getThrower() instanceof AZombieBase) {
                this.explode();
                return;
            }
            ThrowableBounce.bounce(this, blockHit);
        }
    }
}
