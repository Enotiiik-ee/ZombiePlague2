package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.misc.ZpParticlePending;
import ru.bouh.zombieplague2.network.MiscMsg;
import ru.bouh.zombieplague2.network.ZpNetwork;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.registry.ZpParticles;

/**
 * 1.7.10 EntityHolywater (ItemsZp.holywater): a light blue cloud trail; on impact deals 1
 * damage and adds 100 to the target's "holy" counter (broadcast to nearby clients through
 * PacketHoly), heals undead-facing logic in the EntityManager port later. Breaks on the first
 * block hit, except on endermen.
 */
public class EntityHolywater extends EntityThrowableZPBase {
    public EntityHolywater(EntityType<? extends EntityHolywater> type, Level level) {
        super(type, level);
    }

    public static EntityHolywater create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityHolywater bottle = new EntityHolywater(ZpEntities.HOLYWATER.get(), level);
        bottle.initFromThrower(thrower, speed, inaccuracy);
        return bottle;
    }

    private void spawnCloud(double x, double y, double z, double vx, double vy, double vz) {
        ZpParticlePending.cloudRed = 0.8F;
        ZpParticlePending.cloudGreen = 1.0F;
        ZpParticlePending.cloudBlue = 1.0F;
        ZpParticlePending.cloudScale = 1.2F - this.random.nextFloat() * 0.4F;
        this.level().addParticle(ZpParticles.COLORED_CLOUD.get(), x, y, z, vx, vy, vz);
    }

    private void spawnParticles() {
        for (int i = 0; i < 4; i++) {
            this.spawnCloud(this.getX(), this.getY(), this.getZ(),
                    this.random.nextGaussian() * 0.05, this.random.nextGaussian() * 0.05, this.random.nextGaussian() * 0.05);
        }
    }

    private void spawnParticlesImpact(double x, double y, double z) {
        double mx = this.getDeltaMovement().x;
        double my = this.getDeltaMovement().y;
        double mz = this.getDeltaMovement().z;
        for (int i = 0; i < 42; i++) {
            this.spawnCloud(x, y, z,
                    (this.random.nextGaussian() - mx) * 0.05,
                    (this.random.nextGaussian() - my) * 0.05 + 0.1,
                    (this.random.nextGaussian() - mz) * 0.05);
        }
        ItemParticleOption option = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ZpItems.HOLYWATER.get()));
        for (int i = 0; i < 8; i++) {
            this.level().addParticle(option, x, y, z,
                    (this.random.nextGaussian() - mx) * 0.05,
                    (this.random.nextGaussian() - my) * 0.05 + 0.1,
                    (this.random.nextGaussian() - mz) * 0.05);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 2 && this.level().isClientSide) {
            this.spawnParticles();
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (!this.level().isClientSide) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.NEUTRAL, 1.2F, 1.2F + this.random.nextFloat() * 0.4F);
        }
        if (entityHit != null) {
            if (this.level().isClientSide) {
                if (!(entityHit instanceof EnderMan)) {
                    this.discard();
                }
                return;
            }
            if (entityHit.isAlive()
                    && (!(this.getThrower() instanceof AZombieBase) || !(entityHit instanceof AZombieBase))) {
                LivingEntity owner = this.getThrower();
                entityHit.hurt(owner != null ? this.damageSources().mobProjectile(this, owner)
                        : this.damageSources().generic(), 1.0F);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK,
                        SoundSource.NEUTRAL, 1.0F, 0.8F);
                CompoundTag data = entityHit.getPersistentData();
                data.putInt("holy", data.getInt("holy") + 100);
                if (this.level() instanceof ServerLevel server) {
                    // 1.7.10 PacketHoly: nearby clients add 100 to the entity's "holy" counter.
                    ZpNetwork.CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                                    this.getX(), this.getY(), this.getZ(), 256.0D, server.dimension())),
                            new MiscMsg.Holy(entityHit.getId()));
                }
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
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK,
                        SoundSource.NEUTRAL, 1.0F, 0.8F);
                // 1.7.10 Block.onEntityCollidedWithBlock
                state.entityInside(this.level(), pos, this);
            } else {
                this.spawnParticlesImpact(blockHit.getLocation().x, blockHit.getLocation().y, blockHit.getLocation().z);
            }
            this.discard();
        }
    }
}
