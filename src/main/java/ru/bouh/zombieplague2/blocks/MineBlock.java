package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 1.7.10 BlockMine (BlockPressurePlate, Material.iron, Sensitivity.mobs).
 *
 * <ul>
 *   <li>a mob stepping on the plate arms it (POWERED=true, click sound, 5-tick check timer);</li>
 *   <li>while armed it re-checks every 5 ticks; once no living entity stands on the plate it
 *       plays the click-off sound and explodes with power 3.0 (no block damage), removing itself;</li>
 *   <li>instead of dropping anything when destroyed (dropBlockAsItemWithChance) it explodes 3.0
 *       without block damage; the same happens when the supporting block disappears;</li>
 *   <li>1.7.10 BlockBasePressurePlate gives weak power equal to the metadata (0 or 1).</li>
 * </ul>
 */
public class MineBlock extends Block {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);
    private static final AABB TRIGGER_BOX = new AABB(0.125, 0.0, 0.125, 0.875, 0.25, 0.875);
    private static final int TICK_RATE = 5;

    public MineBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!state.canSurvive(level, pos)) {
            // 1.7.10 BlockBasePressurePlate drops the plate when its support is gone; BlockMine explodes instead
            if (level instanceof ServerLevel server) {
                explodeNoBlocks(server, pos);
            }
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    private static void explodeNoBlocks(ServerLevel level, BlockPos pos) {
        // 1.7.10 createExplosion(null, x, y, z, 3.0F, true, false): smoking, no block griefing
        level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 3.0F, Level.ExplosionInteraction.NONE);
    }

    /** 1.7.10 getPlateState: 1 if a living entity (mobs sensitivity) is inside the sensitive box, else 0. */
    private int getPlateState(Level level, BlockPos pos) {
        List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, TRIGGER_BOX.move(pos));
        for (LivingEntity entity : list) {
            if (!entity.isIgnoringBlockTriggers() && entity.isAlive()) {
                return 1;
            }
        }
        return 0;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide) {
            return;
        }
        if (!state.getValue(POWERED)) {
            this.setStateIfMobInteractsWithPlate(level, pos, state, 0);
        }
    }

    private void setStateIfMobInteractsWithPlate(Level level, BlockPos pos, BlockState state, int oldPower) {
        int power = this.getPlateState(level, pos);
        boolean wasPowered = oldPower > 0;
        boolean nowPowered = power > 0;
        if (oldPower != power) {
            level.setBlock(pos, state.setValue(POWERED, nowPowered), 3);
        }
        if (!nowPowered && wasPowered) {
            level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D,
                    SoundEvents.STONE_PRESSURE_PLATE_CLICK_OFF, SoundSource.BLOCKS, 0.3F, 0.5F);
            if (level instanceof ServerLevel server) {
                explodeNoBlocks(server, pos);
                level.removeBlock(pos, false);
            }
        } else if (nowPowered && !wasPowered) {
            level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D,
                    SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, SoundSource.BLOCKS, 0.3F, 0.6F);
        }
        if (nowPowered) {
            level.scheduleTick(pos, this, TICK_RATE);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED)) {
            this.setStateIfMobInteractsWithPlate(level, pos, state, 1);
        }
    }

    // 1.7.10 dropBlockAsItemWithChance: (re)explode 3.0 instead of dropping anything
    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool) {
        if (!level.isClientSide) {
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 3.0F, Level.ExplosionInteraction.NONE);
        }
    }

    @Override
    public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        if (!level.isClientSide) {
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 3.0F, Level.ExplosionInteraction.NONE);
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        // 1.7.10 getPowerFromMeta(meta) returns the metadata itself: 0 or 1
        return state.getValue(POWERED) ? 1 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 1 : 0;
    }
}
