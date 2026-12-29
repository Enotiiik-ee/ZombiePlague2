package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.7.10 BlockFirestone: isFireSource(...) returns true for every side (fire burns on top forever),
 * drops cobblestone, looks like vanilla cobblestone.
 */
public class FireStoneBlock extends Block {
    public FireStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFireSource(BlockState state, LevelReader level, BlockPos pos, Direction direction) {
        return true;
    }
}
