package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 1.7.10 BlockTorchLamp: a small wall/floor lamp (not a torch stick).
 *
 * <p>Placement rules and support checks are the same as for BlockTorch in 1.7.10: it can stand on a
 * solid top surface or be mounted on a solid wall side, and it breaks with drops when its support
 * disappears. The outline boxes are the exact bounding boxes from BlockTorchLamp.collisionRayTrace
 * (meta 1..4 = walls, 5 = floor). Drops come from the loot table (10% redstone, 5% glowstone dust).
 */
public class TorchLampBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    // meta 5 / standing: 0.4..0.6 x 0..0.6 x 0.4..0.6
    private static final VoxelShape STANDING_SHAPE = Block.box(6.4, 0.0, 6.4, 9.6, 9.6, 9.6);
    // meta 1: 0..0.3 x 0.2..0.8 x 0.35..0.65
    private static final VoxelShape EAST_SHAPE = Block.box(0.0, 3.2, 5.6, 4.8, 12.8, 10.4);
    // meta 2: 0.7..1.0 x 0.2..0.8 x 0.35..0.65
    private static final VoxelShape WEST_SHAPE = Block.box(11.2, 3.2, 5.6, 16.0, 12.8, 10.4);
    // meta 3: 0.35..0.65 x 0.2..0.8 x 0..0.3
    private static final VoxelShape NORTH_SHAPE = Block.box(5.6, 3.2, 0.0, 10.4, 12.8, 4.8);
    // meta 4: 0.35..0.65 x 0.2..0.8 x 0.7..1.0
    private static final VoxelShape SOUTH_SHAPE = Block.box(5.6, 3.2, 11.2, 10.4, 12.8, 16.0);

    public TorchLampBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    private static VoxelShape shapeFor(Direction facing) {
        return switch (facing) {
            case EAST -> EAST_SHAPE;
            case WEST -> WEST_SHAPE;
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            default -> STANDING_SHAPE;
        };
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        if (clicked == Direction.DOWN) {
            return null;
        }
        // FACING points away from the support: clicking a wall side mounts the lamp on that side
        BlockState state = this.defaultBlockState().setValue(FACING, clicked);
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        if (facing == Direction.UP) {
            return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
        }
        BlockPos supportPos = pos.relative(facing.getOpposite());
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!state.canSurvive(level, pos)) {
            // 1.7.10 drops the lamp (dropBlockAsItem) before removing it when its support is gone
            if (level instanceof ServerLevel serverLevel) {
                Block.dropResources(state, serverLevel, pos);
            }
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
}
