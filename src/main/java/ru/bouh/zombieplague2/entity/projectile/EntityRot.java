package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.medicine.LegacyPotionEffect;
import ru.bouh.zombieplague2.misc.ZpParticlePending;
import ru.bouh.zombieplague2.registry.ZpEffects;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.registry.ZpSounds;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 EntityRot (FoodRotMass): 3 damage to non-zombies, random effect: poison 120,
 * hunger 160 or dehydration 160 ticks (1 in 4 nothing), 1% chance of the zombie plague
 * (21600 ticks) when the target is not infected yet; swamp cloud trail and fizz sound.
 */
public class EntityRot extends EntityThrowableZPBase {
    public EntityRot(EntityType<? extends EntityRot> type, Level level) {
        super(type, level);
    }

    public static EntityRot create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityRot rot = new EntityRot(ZpEntities.ROT.get(), level);
        rot.initFromThrower(thrower, speed, inaccuracy);
        return rot;
    }

    private void spawnCloud(double x, double y, double z, double vx, double vy, double vz) {
        ZpParticlePending.cloudRed = 0.85F;
        ZpParticlePending.cloudGreen = 1.0F;
        ZpParticlePending.cloudBlue = 0.6F;
        ZpParticlePending.cloudScale = 1.2F;
        this.level().addParticle(ZpParticles.COLORED_CLOUD.get(), x, y, z, vx, vy, vz);
    }

    private void spawnParticles() {
        // 1.7.10 EntityParticleSwampCloud: life 60, drag 0.98, gentle downward drift
        for (int i = 0; i < 3; i++) {
            double vx = (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
            double vz = (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
            this.spawnCloud(this.getX(), this.getY(), this.getZ(), vx, -0.05D, vz);
        }
    }

    private void spawnParticlesImpact(double x, double y, double z) {
        double mx = this.getDeltaMovement().x;
        double my = this.getDeltaMovement().y;
        double mz = this.getDeltaMovement().z;
        ItemParticleOption option = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ZpItems.ROT_MASS.get()));
        for (int i = 0; i < 8; i++) {
            this.level().addParticle(option, x, y, z,
                    (this.random.nextGaussian() - mx) * 0.05,
                    (this.random.nextGaussian() - my) * 0.05 + 0.1,
                    (this.random.nextGaussian() - mz) * 0.05);
        }
        for (int i = 0; i < 12; i++) {
            this.spawnCloud(x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.tickCount > 2) {
                this.spawnParticles();
            }
            if (this.tickCount == 1 || this.tickCount % 25 == 0) {
                SoundUtils.playClientMovingSoundVanilla(this, SoundEvents.FIRE_EXTINGUISH, 0.6F, 1.0F);
            }
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (entityHit != null) {
            if (this.level().isClientSide) {
                return;
            }
            if (entityHit.isAlive() && !(entityHit instanceof AZombieBase)) {
                LivingEntity owner = this.getThrower();
                entityHit.hurt(owner != null ? this.damageSources().mobProjectile(this, owner)
                        : this.damageSources().generic(), 3.0F);
                if (entityHit instanceof LivingEntity living) {
                    switch (this.random.nextInt(4)) {
                        case 0 -> LegacyPotionEffect.of(19, 120).applyTo(living);
                        case 1 -> LegacyPotionEffect.of(17, 160).applyTo(living);
                        case 2 -> LegacyPotionEffect.of(31, 160).applyTo(living);
                        default -> {
                        }
                    }
                    if (!living.hasEffect(ZpEffects.ZOMBIE_PLAGUE.get()) && this.random.nextFloat() <= 0.01F) {
                        LegacyPotionEffect.of(26, 21600).applyTo(living);
                    }
                }
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ZpSounds.IMPACTMEAT.get(),
                        SoundSource.NEUTRAL, 1.0F, 0.6F + this.random.nextFloat() * 0.2F);
                if (!(entityHit instanceof EnderMan)) {
                    this.discard();
                }
            }
            return;
        }
        if (blockHit != null) {
            BlockPos pos = blockHit.getBlockPos();
            if (!this.level().isClientSide) {
                BlockState state = this.level().getBlockState(pos);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ZpSounds.IMPACTMEAT.get(),
                        SoundSource.NEUTRAL, 1.0F, 0.6F + this.random.nextFloat() * 0.2F);
                state.entityInside(this.level(), pos, this);
            } else {
                this.spawnParticlesImpact(blockHit.getLocation().x, blockHit.getLocation().y, blockHit.getLocation().z);
            }
            this.discard();
        }
    }
}
