package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.registry.ZpEffects;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 EntityRock / EntityTrashBrick / EntityTrashBone / EntityTrashRottenFlesh: trash thrown
 * by zombies at targets standing 3+ blocks above them (AZombieBase throw block).
 */
public class EntityTrashProjectile extends EntityThrowableZPBase {
    public enum Variant {
        ROCK(Items.COBBLESTONE, 6.0F, 0.5F, 1),
        BRICK(Items.BRICK, 2.0F, 1.0F, 4),
        BONE(Items.BONE, 2.0F, 1.0F, 8),
        FLESH(Items.ROTTEN_FLESH, 2.0F, 1.0F, 8);

        public final Item item;
        public final float damage;
        public final float breakScale;
        public final int breakBonus;

        Variant(Item item, float damage, float breakScale, int breakBonus) {
            this.item = item;
            this.damage = damage;
            this.breakScale = breakScale;
            this.breakBonus = breakBonus;
        }
    }

    private final Variant variant;

    public EntityTrashProjectile(EntityType<? extends EntityTrashProjectile> type, Level level) {
        this(type, level, Variant.BRICK);
    }

    public EntityTrashProjectile(EntityType<? extends EntityTrashProjectile> type, Level level, Variant variant) {
        super(type, level);
        this.variant = variant;
    }

    public Variant getVariant() {
        return this.variant;
    }

    public static EntityTrashProjectile create(Level level, LivingEntity thrower, Variant variant) {
        EntityType<? extends EntityTrashProjectile> type = switch (variant) {
            case ROCK -> ZpEntities.TRASH_ROCK.get();
            case BRICK -> ZpEntities.TRASH_BRICK.get();
            case BONE -> ZpEntities.TRASH_BONE.get();
            case FLESH -> ZpEntities.TRASH_FLESH.get();
        };
        EntityTrashProjectile projectile = new EntityTrashProjectile(type, level, variant);
        projectile.initFromThrower(thrower, 0.0F, 0.0F);
        return projectile;
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (entityHit != null) {
            if (!this.level().isClientSide) {
                if (entityHit.isAlive() && (!(this.getThrower() instanceof AZombieBase) || !(entityHit instanceof AZombieBase))) {
                    LivingEntity owner = this.getThrower();
                    boolean damaged = entityHit.hurt(owner != null
                            ? this.damageSources().mobProjectile(this, owner)
                            : this.damageSources().generic(), this.variant.damage);
                    if (damaged && entityHit instanceof LivingEntity living) {
                        this.applyEffects(living);
                    }
                    this.playImpactSound(false);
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
            this.playImpactSound(true);
            float hardness = state.getDestroySpeed(this.level(), pos);
            if (hardness >= 0.0F && ZpGameRules.zombiesCanMine(this.level())) {
                boolean canBreak = switch (this.variant) {
                    case ROCK -> this.random.nextInt((int) (hardness * 0.5F) + 1) == 0;
                    case BRICK -> hardness <= 50.0F && this.random.nextInt((int) hardness + 4) == 0;
                    case BONE -> hardness <= 10.0F && this.random.nextInt((int) hardness + 8) == 0;
                    case FLESH -> hardness <= 20.0F && this.random.nextInt((int) hardness + 8) == 0;
                };
                if (canBreak) {
                    this.level().destroyBlock(pos, false);
                }
            }
            this.discard();
        }
    }

    private void applyEffects(LivingEntity living) {
        if (this.variant == Variant.BONE) {
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600));
        } else if (this.variant == Variant.FLESH) {
            switch (this.random.nextInt(5)) {
                case 0 -> living.addEffect(new MobEffectInstance(MobEffects.POISON, 300));
                case 1 -> living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 1200));
                case 3 -> living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600));
                case 4 -> living.addEffect(new MobEffectInstance(ZpEffects.DEHYDRATION.get(), 1200));
                default -> {
                }
            }
        }
    }

    private void playImpactSound(boolean block) {
        SoundEvent sound;
        float pitch;
        if (this.variant == Variant.ROCK || this.variant == Variant.BRICK) {
            sound = SoundEvents.STONE_BREAK;
            pitch = 0.8F;
        } else {
            sound = ZpSounds.IMPACTMEAT.get();
            pitch = 1.2F + this.random.nextFloat() * 0.2F;
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.NEUTRAL, 1.0F, pitch);
        if (block && this.variant == Variant.BONE) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.STONE_BREAK, SoundSource.NEUTRAL, 1.0F, 0.8F);
        }
    }

    private void spawnImpactParticles(double x, double y, double z) {
        ItemParticleOption option = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(this.variant.item));
        for (int i = 0; i < 8; i++) {
            this.level().addParticle(option, x, y, z,
                    (this.random.nextGaussian() - this.getDeltaMovement().x) * 0.05,
                    (this.random.nextGaussian() - this.getDeltaMovement().y) * 0.05 + 0.1,
                    (this.random.nextGaussian() - this.getDeltaMovement().z) * 0.05);
        }
    }
}
