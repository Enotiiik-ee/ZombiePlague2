package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 1.7.10 BlockToxicwater (FluidsZp.toxicWater -> block toxicWater_block, quanta per block 14).
 * A lily pad above is destroyed with 6 cloud particles (no sound in 1.7.10);
 * fish hooks inside the fluid are removed.
 */
public class ZpToxicWaterBlock extends LiquidBlock {
    public ZpToxicWaterBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        BlockPos above = pos.above();
        if (!level.isClientSide && level.getBlockState(above).is(Blocks.LILY_PAD)) {
            // 1.7.10 ParticleCloud: pos (x+0.5, y+1, z+0.5), velocity (0, 0.1, 0),
            // colour (0.8, 0.7, 0.5), scale 1.0, 6 particles, radius 32 (no sound in 1.7.10).
            ru.bouh.zombieplague2.network.ParticleMessages.sendCloud(level,
                    above.getX() + 0.5D, above.getY(), above.getZ() + 0.5D,
                    0.0D, 0.1D, 0.0D, 0.8F, 0.7F, 0.5F, 1.0F, 6);
            level.destroyBlock(above, false);
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof FishingHook) {
            entity.discard();
        }
    }
}
