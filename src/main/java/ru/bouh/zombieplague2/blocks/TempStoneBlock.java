package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.7.10 BlockTempStone: setTickRandomly(true); on a random tick, with 50% chance the block
 * removes itself (destroyBlock(pos, false)), drops nothing.
 */
public class TempStoneBlock extends Block {
    public TempStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextBoolean()) {
            level.destroyBlock(pos, false);
        }
    }
}
