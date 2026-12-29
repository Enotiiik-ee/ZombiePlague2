package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 ru.BouH_.fun.rockets.EntityJavelinRocket: FIM-92 Stinger-like homing rocket of ItemJavelin
 * (speed 2.2, charge 260 ticks, gravity 0.04, explosion radius 6 with fire). It flies straight
 * until the target is within 8 blocks (64 squared) — attack mode — then turns toward the target
 * (x, y, z without eye height) every tick and detonates at <= 0.5 squared or after chargingTicks.
 * Client trail: grey cloud + flames approximated with CUSTOM_CLOUD and vanilla FLAME.
 */
public class EntityJavelinRocket extends EntityDetectableRocketZp {
    private Entity entityHit;
    private boolean startAttack;
    private boolean readyToDestroy;

    public EntityJavelinRocket(EntityType<? extends EntityJavelinRocket> type, Level level) {
        super(type, level);
    }

    public EntityJavelinRocket(Level level, LivingEntity thrower, float inaccuracy) {
        super(ZpEntities.JAVELIN_ROCKET.get(), level);
        this.initFromThrower(thrower, 2.2F, inaccuracy);
    }

    @Override
    protected void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(),
                this.getY() + this.getBbHeight() / 16.0F, this.getZ(), 6.0F, true, true, false);
        this.discard();
    }

    public void setInfo(Entity entityHit) {
        this.entityHit = entityHit;
    }

    public void spawnParticles() {
        Vec3 motion = this.getDeltaMovement();
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale = 1.0F;
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(ZpParticles.COLORED_CLOUD.get(),
                    this.getX() - motion.x * 2.0, this.getY() - motion.y * 2.0, this.getZ() - motion.z * 2.0,
                    -motion.x * 0.2F, -motion.y * 0.2F, -motion.z * 0.2F);
        }
        ru.bouh.zombieplague2.misc.ZpParticlePending.flameScale = 3.0F;
        for (int i = 0; i < 12; i++) {
            this.level().addParticle(ZpParticles.ZP_FLAME.get(),
                    this.getX() - motion.x, this.getY() - motion.y, this.getZ() - motion.z,
                    -motion.x * 0.4F, -motion.y * 0.4F, -motion.z * 0.4F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isRemoved()) {
            if (this.entityHit != null && this.entityHit.isAlive() && this.tickCount <= this.chargingTicks()) {
                double x = this.entityHit.getX();
                double y = this.entityHit.getY();
                double z = this.entityHit.getZ();
                if (!this.readyToDestroy) {
                    double d = this.distanceToSqr(x, this.getY(), z);
                    if (d <= 8.0) {
                        this.readyToDestroy = true;
                    } else if (d <= 64.0) {
                        this.startAttack = true;
                    }
                }
                double d0 = x - this.getX();
                double d1 = y - this.getY();
                double d2 = z - this.getZ();
                double d3 = Math.sqrt(d0 * d0 + d2 * d2);
                float f = (float) (Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
                float f1 = (float) (-(Math.atan2(d1, d3) * 180.0 / Math.PI));
                this.setXRot(f1);
                this.setYRot(f);
                double mx = -Mth.sin(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
                double mz = Mth.cos(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
                double my;
                if (this.readyToDestroy) {
                    my = -Mth.sin((this.getXRot() + this.getGravityOffset()) / 180.0F * (float) Math.PI);
                } else {
                    my = this.startAttack ? 0.4F : 0.2F;
                }
                if (this.distanceToSqr(x, y, z) <= 0.5) {
                    this.onImpact(null, null);
                }
                this.shoot(mx, my, mz, 2.2F, 0.0F);
            } else {
                this.onImpact(null, null);
            }
            if (this.level().isClientSide) {
                this.spawnParticles();
                this.playSound();
            }
        }
    }

    @Override
    public int chargingTicks() {
        return 260;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.04F;
    }
}
