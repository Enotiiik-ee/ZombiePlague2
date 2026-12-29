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
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.utils.PluginUtils;

/**
 * 1.7.10 EntityRock (ItemsZp.rock): 6 damage, stone sound, breaks a block with chance
 * 1 / (hardness * 0.5 + 1) unless the thrower is a zombie and the world forbids zombie mining.
 * Undead rocks thrown by zombies use EntityTrashProjectile (Variant.ROCK) instead.
 */
public class EntityRock extends EntityThrowableZPBase {
    public EntityRock(EntityType<? extends EntityRock> type, Level level) {
        super(type, level);
    }

    public static EntityRock create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityRock rock = new EntityRock(ZpEntities.ROCK.get(), level);
        rock.initFromThrower(thrower, speed, inaccuracy);
        return rock;
    }

    private void spawnParticlesImpact(double x, double y, double z) {
        double mx = this.getDeltaMovement().x;
        double my = this.getDeltaMovement().y;
        double mz = this.getDeltaMovement().z;
        ItemParticleOption option = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ZpItems.ROCK.get()));
        for (int i = 0; i < 8; i++) {
            this.level().addParticle(option, x, y, z,
                    (this.random.nextGaussian() - mx) * 0.05,
                    (this.random.nextGaussian() - my) * 0.05 + 0.1,
                    (this.random.nextGaussian() - mz) * 0.05);
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (entityHit != null) {
            if (this.level().isClientSide) {
                return;
            }
            if (entityHit.isAlive()
                    && (!(this.getThrower() instanceof AZombieBase) || !(entityHit instanceof AZombieBase))) {
                LivingEntity owner = this.getThrower();
                entityHit.hurt(owner != null ? this.damageSources().mobProjectile(this, owner)
                        : this.damageSources().generic(), 6.0F);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.STONE_BREAK,
                        SoundSource.NEUTRAL, 1.0F, 0.8F);
                if (!(entityHit instanceof EnderMan)) {
                    this.discard();
                }
            }
            return;
        }
        if (blockHit != null) {
            BlockPos pos = blockHit.getBlockPos();
            if (this.level().isClientSide) {
                this.spawnParticlesImpact(blockHit.getLocation().x, blockHit.getLocation().y, blockHit.getLocation().z);
                this.discard();
                return;
            }
            BlockState state = this.level().getBlockState(pos);
            int hardness = (int) state.getDestroySpeed(this.level(), pos);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.STONE_BREAK,
                    SoundSource.NEUTRAL, 1.0F, 0.8F);
            if (hardness >= 0 && this.random.nextInt((int) (hardness * 0.5F) + 1) == 0) {
                if ((ZpGameRules.zombiesCanMine(this.level()) || !(this.getThrower() instanceof AZombieBase))
                        && !PluginUtils.isInPrivate2(this.level(), pos.getX(), pos.getY(), pos.getZ())) {
                    this.level().destroyBlock(pos, false);
                }
                state.entityInside(this.level(), pos, this);
            }
            this.discard();
        }
    }
}
