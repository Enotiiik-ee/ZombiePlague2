package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;

/**
 * 1.7.10 BlockPumpkinNew (extends BlockPumpkin): a lit pumpkin block with a block entity.
 * Face points toward the placer (1.7.10 meta 0..3 -> HorizontalDirectionalBlock.FACING).
 * After 12000 ticks {@link ZpPumpkinBlockEntity} turns it into an unlit carved pumpkin
 * (1.7.10 Blocks.pumpkin -> minecraft:carved_pumpkin) and plays the "fizz" sound.
 */
public class ZpPumpkinBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public ZpPumpkinBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ZpPumpkinBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ZpBlockEntities.PUMPKIN.get()) {
            return null;
        }
        // createTickerHelper lives on BaseEntityBlock, this block extends HorizontalDirectionalBlock
        return (BlockEntityTicker<T>) (BlockEntityTicker<ZpPumpkinBlockEntity>) ZpPumpkinBlockEntity::serverTick;
    }
}
