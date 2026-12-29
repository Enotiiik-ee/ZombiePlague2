package ru.bouh.zombieplague2.fun.rockets;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.entity.projectile.EntityRocketZPBase;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDefenceRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 ru.BouH_.fun.rockets.EntityIglaRocket: Igla MANPADS interceptor (speed 3.9, charge 100
 * ticks, gravity 0.05, explosion radius 2 without fire/smoke). Guides toward entityToDestroy
 * (its eye position) while charging, detonates at distance <= 2.0, or after 40 ticks without a
 * target / after the seek punishment countdown.
 * Note: the rockets set keeps only the ported rocket classes (currently EntityJavelinRocket);
 * in 1.7.10 it also listed R27, Ovod, Bastion, Iskander, Kalibr, KalibrGuided, X101 and Geran2.
 */
public class EntityIglaRocket extends EntityDefenceRocketZp {
    public static final Set<Class<? extends EntityDetectableRocketZp>> rockets = new HashSet<>();
    public Entity entityToDestroy;

    public EntityIglaRocket(EntityType<? extends EntityIglaRocket> type, Level level) {
        super(type, level);
    }

    public EntityIglaRocket(Level level, LivingEntity thrower, float inaccuracy) {
        super(ZpEntities.IGLA_ROCKET.get(), level);
        this.initFromThrower(thrower, 3.9F, inaccuracy);
    }

    @Override
    protected void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(),
                this.getY() + this.getBbHeight() / 16.0F, this.getZ(), 2.0F, false, false, false);
        this.discard();
    }

    public void spawnParticles() {
        Vec3 motion = this.getDeltaMovement();
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale = 1.5F;
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(ZpParticles.COLORED_CLOUD.get(),
                    this.getX() - motion.x * 2.0, this.getY() - motion.y * 2.0, this.getZ() - motion.z * 2.0,
                    -motion.x * 0.2F, -motion.y * 0.2F, -motion.z * 0.2F);
        }
        ru.bouh.zombieplague2.misc.ZpParticlePending.flameScale = 2.0F;
        for (int i = 0; i < 10; i++) {
            this.level().addParticle(ZpParticles.ZP_FLAME.get(),
                    this.getX() - motion.x, this.getY() - motion.y, this.getZ() - motion.z,
                    -motion.x * 0.4F, -motion.y * 0.4F, -motion.z * 0.4F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.entityToDestroy != null && this.entityToDestroy.isAlive()) {
            if (this.seekPunishment == 0) {
                if (!this.entityToDestroy.isRemoved() && this.isCharging) {
                    if (this.distanceTo(this.entityToDestroy) <= 2.0F) {
                        if (this.entityToDestroy instanceof EntityRocketZPBase rocket) {
                            rocket.onImpact(null, null);
                        }
                        this.onImpact(null, null);
                    }
                    double atX = this.entityToDestroy.getX();
                    double atY = this.entityToDestroy.getY() + this.entityToDestroy.getEyeHeight();
                    double atZ = this.entityToDestroy.getZ();
                    double d0 = atX - this.getX();
                    double d1 = atY - this.getY();
                    double d2 = atZ - this.getZ();
                    double d3 = Math.sqrt(d0 * d0 + d2 * d2);
                    float f3 = (float) (Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
                    float f4 = (float) (-(Math.atan2(d1, d3) * 180.0 / Math.PI));
                    this.setXRot(f4);
                    this.setYRot(f3);
                    double mx = -Mth.sin(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
                    double mz = Mth.cos(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
                    double my = -Mth.sin((this.getXRot() + this.getGravityOffset()) / 180.0F * (float) Math.PI);
                    this.shoot(mx, my, mz, 3.9F, 0.0F);
                } else if (this.tickCount >= 40) {
                    this.onImpact(null, null);
                }
            } else if (this.seekPunishment-- == 1) {
                this.onImpact(null, null);
            }
        }
        if (this.level().isClientSide) {
            this.spawnParticles();
            this.playSound();
        }
    }

    @Override
    public int getFinalPunishment() {
        return 41;
    }

    public void setInfo(Entity entityHit) {
        this.entityToDestroy = entityHit;
        if (entityHit instanceof EntityDetectableRocketZp rocketDetectable) {
            if (rocketDetectable.canBeDetected() && !rocketDetectable.isDetected()) {
                rocketDetectable.setDetected(this);
            }
        }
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
        rockets.add(EntityJavelinRocket.class);
        rockets.add(EntityR27Rocket.class);
        rockets.add(EntityOvodRocket.class);
        rockets.add(EntityBastionRocket.class);
        rockets.add(EntityIskanderRocket.class);
        rockets.add(EntityKalibrRocket.class);
        rockets.add(EntityKalibrGuidedRocket.class);
        rockets.add(EntityX101Rocket.class);
        rockets.add(EntityGeran2.class);
    }
}
