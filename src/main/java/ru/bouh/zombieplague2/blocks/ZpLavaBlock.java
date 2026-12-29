package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;
import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 BlockLavaZp + TileLava (FluidsZp.newLava -> block lava_new).
 *
 * <ul>
 *   <li>entities inside are set on fire for 5 seconds;</li>
 *   <li>light level 15, explosion resistance 100;</li>
 *   <li>water contact (onBlockAdded / onNeighborBlockChange): neighbour water turns this block into
 *       temp_stone, water below turns into temp_stone, water above turns a source block into obsidian
 *       (30%) or stone, and removes flowing lava + the water block; the "fizz" sound with 8 large smoke
 *       particles plays;</li>
 *   <li>random tick: vanilla-like lava fire spread on flammable blocks;</li>
 *   <li>TileLava: a source block cools down after 6000 ticks and turns into cobblestone.</li>
 * </ul>
 */
public class ZpLavaBlock extends LiquidBlock implements EntityBlock {
    public ZpLavaBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide) {
            checkWater(level, pos, state);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            checkWater(level, pos, state);
        }
    }

    private static boolean isWater(Level level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }

    /** 1.7.10 BlockLavaZp.checkNeighbours. */
    private static void checkWater(Level level, BlockPos pos, BlockState state) {
        if (!level.getBlockState(pos).is(ZpBlocks.LAVA_NEW.get())) {
            return;
        }
        if (isWater(level, pos.west()) || isWater(level, pos.east()) || isWater(level, pos.north()) || isWater(level, pos.south())) {
            level.setBlock(pos, ZpBlocks.TEMP_STONE.get().defaultBlockState(), 3);
            fizz(level, pos);
        } else if (isWater(level, pos.below())) {
            level.setBlock(pos.below(), ZpBlocks.TEMP_STONE.get().defaultBlockState(), 3);
            fizz(level, pos.below());
        } else if (isWater(level, pos.above())) {
            if (state.getValue(LiquidBlock.LEVEL) == 0) {
                Block result = level.random.nextFloat() <= 0.3F ? Blocks.OBSIDIAN : Blocks.STONE;
                level.setBlock(pos, result.defaultBlockState(), 3);
            } else {
                level.removeBlock(pos.above(), false);
                level.removeBlock(pos, false);
            }
            fizz(level, pos);
        }
    }

    private static void fizz(Level level, BlockPos pos) {
        // 1.7.10: random.fizz, volume 0.5, pitch 2.6 + (rnd - rnd) * 0.8, 8 "largesmoke" particles
        level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F,
                2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D,
                    8, 0.5D, 0.0D, 0.5D, 0.0D);
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide) {
            entity.setSecondsOnFire(5); // 1.7.10: entityIn.setFire(5)
        }
    }

    /** 1.7.10 BlockLavaZp.updateTick: the fire-spreading part of vanilla lava's random tick. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int l = random.nextInt(4);
        BlockPos current = pos;
        for (int i = 0; i < l; i++) {
            current = current.offset(random.nextInt(4) - 1, 1, random.nextInt(4) - 1);
            BlockState at = level.getBlockState(current);
            if (at.isAir()) {
                if (isFlammable(level, current.west()) || isFlammable(level, current.east())
                        || isFlammable(level, current.north()) || isFlammable(level, current.south())
                        || isFlammable(level, current.below()) || isFlammable(level, current.above())) {
                    level.setBlock(current, Blocks.FIRE.defaultBlockState(), 3);
                    return;
                }
            } else if (at.blocksMotion()) {
                return;
            }
        }
        if (l == 0) {
            for (int j = 0; j < 4; j++) {
                BlockPos q = pos.offset(random.nextInt(4) - 1, 0, random.nextInt(4) - 1);
                if (level.getBlockState(q.above()).isAir() && isFlammable(level, q)) {
                    level.setBlock(q.above(), Blocks.FIRE.defaultBlockState(), 3);
                }
            }
        }
    }

    private static boolean isFlammable(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isFlammable(level, pos, Direction.UP);
    }

    /**
     * 1.7.10: an empty bucket cannot take lava_new directly (there is no lava_new bucket).
     * A source block is handled by ZpBlockEvents (gives the vanilla lava bucket, as the 1.7.10
     * vanilla ItemBucket did for Material.lava); flowing lava_new gives nothing.
     */
    @Override
    public net.minecraft.world.item.ItemStack pickupBlock(net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    // ---- TileLava ----

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ZpLavaBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ZpBlockEntities.LAVA_NEW.get()) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<ZpLavaBlockEntity>) ZpLavaBlockEntity::serverTick;
    }
}
