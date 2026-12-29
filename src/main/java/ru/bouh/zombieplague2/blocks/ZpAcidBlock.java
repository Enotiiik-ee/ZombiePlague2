package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * 1.7.10 BlockAcid (FluidsZp.acid -> block acid_block, quanta per block 12).
 *
 * <ul>
 *   <li>when a neighbor changes and a lily pad floats above: the "fizz" sound plays, a cloud of
 *       particles is sent and the lily pad is destroyed without drops;</li>
 *   <li>fish hooks, boats and minecarts inside the fluid are removed (1.7.10 setDead).</li>
 * </ul>
 */
public class ZpAcidBlock extends LiquidBlock {
    public ZpAcidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block block,
                                BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        BlockPos above = pos.above();
        if (!level.isClientSide && level.getBlockState(above).is(Blocks.LILY_PAD)) {
            level.playSound(null, above.getX() + 0.5D, above.getY(), above.getZ() + 0.5D, SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.BLOCKS, 1.0F, 2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
            // 1.7.10 ParticleCloud: pos (x+0.5, y+1, z+0.5) = above block origin in y, velocity (0, 0.1, 0),
            // colour (0.85, 1.0, 0.85), scale 1.0, 12 particles, radius 32.
            ru.bouh.zombieplague2.network.ParticleMessages.sendCloud(level,
                    above.getX() + 0.5D, above.getY(), above.getZ() + 0.5D,
                    0.0D, 0.1D, 0.0D, 0.85F, 1.0F, 0.85F, 1.0F, 12);
            level.destroyBlock(above, false);
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof FishingHook || entity instanceof Boat || entity instanceof AbstractMinecart) {
            entity.discard();
        }
    }
}
