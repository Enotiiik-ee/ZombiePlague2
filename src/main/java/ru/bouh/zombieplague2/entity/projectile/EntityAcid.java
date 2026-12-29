package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.misc.ZpParticlePending;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpParticles;

/** 1.7.10 EntityAcid: green acid cloud trail; damages 1 and poisons, breaks weak blocks. */
public class EntityAcid extends EntityThrowableZPBase {
    public EntityAcid(EntityType<? extends EntityAcid> type, Level level) {
        super(type, level);
    }

    public static EntityAcid create(Level level, LivingEntity thrower) {
        return create(level, thrower, 0.0F, 0.0F);
    }

    /** 1.7.10 EntityAcid(World, EntityLivingBase, speed, inac): thrown by the acid item. */
    public static EntityAcid create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityAcid projectile = new EntityAcid(ZpEntities.ACID.get(), level);
        projectile.initFromThrower(thrower, speed, inaccuracy);
        return projectile;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.tickCount > 2) {
            this.spawnTrailParticles();
        }
    }

    private void spawnCloud(double x, double y, double z, double vx, double vy, double vz) {
        ZpParticlePending.cloudRed = 0.85F;
        ZpParticlePending.cloudGreen = 1.0F;
        ZpParticlePending.cloudBlue = 0.85F;
        ZpParticlePending.cloudScale = 1.2F - this.random.nextFloat() * 0.4F;
        this.level().addParticle(ZpParticles.COLORED_CLOUD.get(), x, y, z, vx, vy, vz);
    }

    private void spawnTrailParticles() {
        for (int i = 0; i < 4; i++) {
            this.spawnCloud(this.getX(), this.getY(), this.getZ(),
                    this.random.nextGaussian() * 0.03, this.random.nextGaussian() * 0.03, this.random.nextGaussian() * 0.03);
        }
    }

    private void spawnImpactParticles(double x, double y, double z) {
        double mx = this.getDeltaMovement().x;
        double my = this.getDeltaMovement().y;
        double mz = this.getDeltaMovement().z;
        for (int i = 0; i < 42; i++) {
            this.spawnCloud(x, y, z,
                    (this.random.nextGaussian() - mx) * 0.05,
                    (this.random.nextGaussian() - my) * 0.05 + 0.1,
                    (this.random.nextGaussian() - mz) * 0.05);
        }
        ItemParticleOption option = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SLIME_BALL));
        for (int i = 0; i < 8; i++) {
            this.level().addParticle(option, x, y, z,
                    (this.random.nextGaussian() - mx) * 0.05,
                    (this.random.nextGaussian() - my) * 0.05 + 0.1,
                    (this.random.nextGaussian() - mz) * 0.05);
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (!this.level().isClientSide) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.NEUTRAL, 1.2F, 0.9F + this.random.nextFloat() * 0.3F);
        }
        if (entityHit != null) {
            if (!this.level().isClientSide) {
                if (entityHit.isAlive() && (!(this.getThrower() instanceof AZombieBase) || !(entityHit instanceof AZombieBase))) {
                    LivingEntity owner = this.getThrower();
                    entityHit.hurt(owner != null ? this.damageSources().mobProjectile(this, owner)
                            : this.damageSources().generic(), 1.0F);
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK,
                            SoundSource.NEUTRAL, 1.0F, 0.8F);
                    // 1.7.10 EntityAcid: +50..75 to the "acid" counter (client copy via PacketAcid)
                    if (ru.bouh.zombieplague2.config.ZpConfig.acidWorksInPrivates
                            && !ru.bouh.zombieplague2.utils.PluginUtils.isInPrivate(this)) {
                        net.minecraft.nbt.CompoundTag data = entityHit.getPersistentData();
                        data.putInt("acid", data.getInt("acid") + 50 + this.random.nextInt(26));
                        if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
                            ru.bouh.zombieplague2.network.ZpNetwork.CHANNEL.send(
                                    net.minecraftforge.network.PacketDistributor.NEAR.with(() ->
                                            new net.minecraftforge.network.PacketDistributor.TargetPoint(
                                                    this.getX(), this.getY(), this.getZ(), 256.0D, server.dimension())),
                                    new ru.bouh.zombieplague2.network.MiscMsg.Acid(entityHit.getId()));
                        }
                    }
                    if (!(entityHit instanceof net.minecraft.world.entity.monster.EnderMan)) {
                        this.discard();
                    }
                }
            } else {
                this.spawnImpactParticles(this.getX(), this.getY(), this.getZ());
            }
            this.discard();
            return;
        }
        if (blockHit != null) {
            BlockPos pos = blockHit.getBlockPos();
            if (this.level().isClientSide) {
                this.spawnImpactParticles(blockHit.getLocation().x, blockHit.getLocation().y, blockHit.getLocation().z);
                this.discard();
                return;
            }
            BlockState state = this.level().getBlockState(pos);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK,
                    SoundSource.NEUTRAL, 1.0F, 0.8F);
            if (this.getThrower() instanceof AZombieBase && ZpGameRules.zombiesCanMine(this.level())) {
                int hardness = (int) state.getDestroySpeed(this.level(), pos);
                if (hardness >= 0 && hardness <= 10 && this.random.nextInt(hardness + 5) == 0
                        && !ru.bouh.zombieplague2.utils.PluginUtils.isInPrivate2(this.level(), pos.getX(), pos.getY(), pos.getZ())) {
                    this.level().destroyBlock(pos, false);
                }
            }
            this.discard();
        }
    }
}

