package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * 1.7.10 ru.BouH_.blocks.BlockLayer (BlocksZp.sand_layer, placed by WeatherRain in deserts):
 * 8 layers (1.7.10 metadata 0..7). Collision and outline height is 2 * (1 + meta) / 16 =
 * layers / 8 blocks (layer 8 is a full block). Needs a non-air block below that is leaves,
 * a full layer of itself, or a solid opaque block; otherwise it pops off without drops. Drops
 * (layers) pieces of sand when broken. Hardness 0.1, sand sound.
 */
public class SandLayerBlock extends Block {
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;

    public SandLayerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS);
    }

    private static VoxelShape shapeFor(int layers) {
        double height = Math.min(1.0D, layers / 8.0D);
        return height >= 1.0D ? Shapes.block() : Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, height, 1.0D);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(LAYERS));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(LAYERS));
    }

    /** 1.7.10 BlockLayer.func_149742_c (canBlockStay): support check for the block above. */
    public static boolean canPlaceAt(BlockGetter level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (below.isAir()) {
            return false;
        }
        if (below.is(net.minecraft.tags.BlockTags.LEAVES)) {
            return true;
        }
        if (below.getBlock() instanceof SandLayerBlock && below.getValue(LAYERS) == 8) {
            return true;
        }
        return below.isSolidRender(level, pos.below()) && below.getFluidState().isEmpty();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canPlaceAt(level, pos);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            level.scheduleTick(pos, this, 2);
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // 1.7.10 BlockLayer.func_150155_m: setBlockToAir without drops
        if (!state.canSurvive(level, pos)) {
            level.removeBlock(pos, false);
        }
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (context.replacingClickedOnBlock()) {
            return state.getValue(LAYERS) < 8 && context.getItemInHand().is(this.asItem());
        }
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState clicked = context.getLevel().getBlockState(context.getClickedPos());
        if (clicked.is(this) && clicked.getValue(LAYERS) < 8) {
            return clicked.setValue(LAYERS, clicked.getValue(LAYERS) + 1);
        }
        return this.defaultBlockState();
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        // 1.7.10 quantityDropped: (meta & 7) + 1 = layers pieces of sand
        return List.of(new ItemStack(Items.SAND, state.getValue(LAYERS)));
    }
}
