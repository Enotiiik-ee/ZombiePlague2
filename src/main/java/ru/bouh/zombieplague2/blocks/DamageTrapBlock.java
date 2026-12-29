package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;

import javax.annotation.Nullable;

/**
 * 1.7.10 BlockStakes / BlockWire (MaterialZp.stakes / wire: immovable, requires a tool, no collision).
 *
 * <p>Mechanics from 1.7.10:
 * <ul>
 *   <li>every living entity inside the block space takes 1 damage (wire: 1 or 2 at random) from a
 *       custom damage source and increases the tile's damage counter;</li>
 *   <li>when the counter reaches hardness * multiplier (stakes 116, wire 70), the first stage turns
 *       into its broken stage (wooden_stakes_stage2 / wire_stage2) with the "break" sound; the
 *       broken stage is removed instead (without drops);</li>
 *   <li>a block with negative hardness (wire3) does not damage and does not wear out;</li>
 *   <li>falling blocks that end up inside are dropped as items and removed.</li>
 * </ul>
 */
public class DamageTrapBlock extends BaseEntityBlock {
    private static final VoxelShape STAKES_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    private static final VoxelShape FULL_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

    private final boolean stakesShape;
    private final float thresholdMultiplier;
    private final boolean brokenStage;
    @Nullable
    private final RegistryObject<Block> nextStage;
    private final ResourceKey<DamageType> damageType;
    private final boolean randomDamage;

    public DamageTrapBlock(boolean stakesShape, float thresholdMultiplier, boolean brokenStage,
                           @Nullable RegistryObject<Block> nextStage, ResourceKey<DamageType> damageType,
                           boolean randomDamage, Properties properties) {
        super(properties);
        this.stakesShape = stakesShape;
        this.thresholdMultiplier = thresholdMultiplier;
        this.brokenStage = brokenStage;
        this.nextStage = nextStage;
        this.damageType = damageType;
        this.randomDamage = randomDamage;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.stakesShape ? STAKES_SHAPE : FULL_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ZpDamageTrapBlockEntity(pos, state);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide) {
            return;
        }
        if (entity instanceof LivingEntity) {
            // 1.7.10: if (field_149782_v >= 0.0F) { ... } -- blocks with negative hardness are inert
            float hardness = state.getDestroySpeed(level, pos);
            if (hardness >= 0.0F) {
                if (level.getBlockEntity(pos) instanceof ZpDamageTrapBlockEntity trap) {
                    if (trap.getDamage() >= hardness * this.thresholdMultiplier) {
                        if (this.brokenStage || this.nextStage == null) {
                            level.destroyBlock(pos, false);
                        } else {
                            level.setBlock(pos, this.nextStage.get().defaultBlockState(), 2);
                        }
                        level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1.0F,
                                1.0F + level.getRandom().nextFloat() * 0.2F);
                    } else {
                        trap.addDamage();
                    }
                }
                float damage = this.randomDamage && level.getRandom().nextBoolean() ? 2.0F : 1.0F;
                DamageSource source = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(this.damageType));
                entity.hurt(source, damage);
            }
        } else if (entity instanceof FallingBlockEntity falling) {
            // 1.7.10: a falling block that lands inside is dropped as an item and removed
            if (!(level instanceof ServerLevel server)) {
                return;
            }
            BlockState fallingState = falling.getBlockState();
            falling.spawnAtLocation(new ItemStack(fallingState.getBlock()));
            falling.discard();
        }
    }
}
