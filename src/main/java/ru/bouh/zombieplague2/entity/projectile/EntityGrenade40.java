package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 ru.BouH_.entity.projectile.EntityGrenade40: 40mm underbarrel grenade (m203). Flies with
 * gravity 0.03, leaves a gun smoke trail on the client and explodes on impact or when burning
 * (radius 6, no fire, smoke).
 */
public class EntityGrenade40 extends EntityThrowableZPBase {
    public final float gravity = 0.03F;

    public EntityGrenade40(EntityType<? extends EntityGrenade40> type, Level level) {
        super(type, level);
    }

    public EntityGrenade40(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        super(ZpEntities.GRENADE_40.get(), level);
        this.initFromThrower(thrower, speed, inaccuracy);
    }

    @Override
    protected float getGravityVelocity() {
        return 0.03F;
    }

    public void spawnParticles() {
        Vec3 motion = this.getDeltaMovement();
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(ZpParticles.GUN_SMOKE.get(),
                    this.getX() - motion.x * 2.0, this.getY() - motion.y * 2.0, this.getZ() - motion.z * 2.0,
                    0.0, 0.0, 0.0);
        }
    }

    public void explode() {
        Player player = this.getThrower() instanceof Player p ? p : null;
        ExplosionUtils.makeExplosion(this.level(), player, this, this.getX(),
                this.getY() + this.getBbHeight() / 16.0F, this.getZ(), 6.0F, false, true, false);
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
            Vec3 motion = this.getDeltaMovement();
            float f = (float) Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            float yaw = (float) (Math.atan2(motion.x, motion.z) * 180.0 / Math.PI);
            float pitch = (float) (Math.atan2(motion.y, f) * 180.0 / Math.PI);
            this.yRotO = yaw;
            this.setYRot(yaw);
            this.xRotO = pitch;
            this.setXRot(pitch);
        }
        if (this.level().isClientSide) {
            this.spawnParticles();
        }
        if (this.isOnFire()) {
            this.explode();
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (!this.level().isClientSide) {
            this.explode();
        }
    }
}
