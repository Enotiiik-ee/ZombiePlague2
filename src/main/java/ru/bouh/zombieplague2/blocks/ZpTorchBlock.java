package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;

/**
 * 1.7.10 BlockTorchBase / BlockTorch1..5.
 *
 * <p>In 1.7.10 a torch is one block with metadata 1..5: 5 = standing on the floor,
 * 1..4 = mounted on a wall. Here that is one FACING state: UP = standing, horizontal = wall
 * mounted and pointing away from its supporting block (the same way vanilla wall torches work).
 * The burn-down chain (torch1 -> torch2 -> torch3 -> torch4 -> torch5) and the rain extinguishing
 * live in {@link ZpTorchBlockEntity}; torch5 has no block entity and no particles.
 */
public class ZpTorchBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    private static final VoxelShape STANDING_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 10.0, 10.0);
    private static final VoxelShape EAST_SHAPE = Block.box(0.0, 3.5, 3.5, 11.0, 12.5, 12.5);
    private static final VoxelShape WEST_SHAPE = Block.box(5.0, 3.5, 3.5, 16.0, 12.5, 12.5);
    private static final VoxelShape NORTH_SHAPE = Block.box(3.5, 3.5, 5.0, 12.5, 12.5, 16.0);
    private static final VoxelShape SOUTH_SHAPE = Block.box(3.5, 3.5, 0.0, 12.5, 12.5, 11.0);

    /** 1..5 = torch1..torch5 in 1.7.10. */
    private final int stage;

    public ZpTorchBlock(int stage, Properties properties) {
        super(properties);
        this.stage = stage;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    public int getStage() {
        return this.stage;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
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
        // FACING points away from the support: clicking a wall side mounts the torch on that side
        // (clicked face = the side of the neighbouring block that was hit, same as the torch's facing)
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
            // 1.7.10 BlockTorch drops itself (dropBlockAsItem) before removing when the support is gone
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                Block.dropResources(state, serverLevel, pos);
            }
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.stage < 5 ? new ZpTorchBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (this.stage >= 5 || level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ZpBlockEntities.TORCH.get(), ZpTorchBlockEntity::serverTick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (this.stage == 5) {
            return;
        }
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.7D;
        double z = pos.getZ() + 0.5D;
        Direction facing = state.getValue(FACING);
        if (this.stage >= 3 && facing.getAxis().isHorizontal()) {
            // BlockTorch3/BlockTorch4: particles shifted by 0.27 along the mounting direction, +0.22 up
            x += facing.getStepX() * 0.27D;
            y += 0.22D;
            z += facing.getStepZ() * 0.27D;
        }
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
        if (this.stage <= 3) {
            // BlockTorch3: smoke + flame; BlockTorch4: smoke only
            level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }
}
