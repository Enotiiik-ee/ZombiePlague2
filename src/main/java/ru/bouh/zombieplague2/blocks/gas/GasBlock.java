package ru.bouh.zombieplague2.blocks.gas;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 1.7.10 BlockGasBase (Material.portal): invisible, no collision, immovable, no drops.
 * In 1.7.10 gas blocks were targetable only in creative while holding a gas block item
 * (canStopRayTrace); the port keeps them untargetable (empty outline shape).
 */
public class GasBlock extends Block {
    public GasBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
}
