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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.registry.ZpEntities;

/** 1.7.10 EntityGlassBottle: empty bottle thrown by zombies, 1 damage, breaks weak blocks. */
public class EntityGlassBottle extends EntityThrowableZPBase {
    public EntityGlassBottle(EntityType<? extends EntityGlassBottle> type, Level level) {
        super(type, level);
    }

    public static EntityGlassBottle create(Level level, LivingEntity thrower) {
        EntityGlassBottle projectile = new EntityGlassBottle(ZpEntities.GLASS_BOTTLE.get(), level);
        projectile.initFromThrower(thrower, 0.0F, 0.0F);
        return projectile;
    }

    private void spawnImpactParticles(double x, double y, double z) {
        ItemParticleOption option = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GLASS_BOTTLE));
        for (int i = 0; i < 16; i++) {
            this.level().addParticle(option, x, y, z,
                    (this.random.nextGaussian() - this.getDeltaMovement().x) * 0.05,
                    (this.random.nextGaussian() - this.getDeltaMovement().y) * 0.05 + 0.1,
                    (this.random.nextGaussian() - this.getDeltaMovement().z) * 0.05);
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (entityHit != null) {
            if (!this.level().isClientSide) {
                if (entityHit.isAlive() && (!(this.getThrower() instanceof AZombieBase) || !(entityHit instanceof AZombieBase))) {
                    LivingEntity owner = this.getThrower();
                    entityHit.hurt(owner != null ? this.damageSources().mobProjectile(this, owner)
                            : this.damageSources().generic(), 1.0F);
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK,
                            SoundSource.NEUTRAL, 1.0F, 0.8F);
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
                if (hardness >= 0 && hardness <= 10 && this.random.nextInt(hardness + 6) == 0
                        && !ru.bouh.zombieplague2.utils.PluginUtils.isInPrivate2(this.level(), pos.getX(), pos.getY(), pos.getZ())) {
                    this.level().destroyBlock(pos, false);
                }
            }
            this.discard();
        }
    }
}
