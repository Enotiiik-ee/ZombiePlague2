package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.fluids.ForgeFlowingFluid;

/**
 * 1.7.10 BlockZPPortal (FluidsZp.portal -> block portalZp, quanta per block 0, luminosity 8):
 * a static, replaceable fluid that never spreads and is always displaceable.
 * The non-spreading behaviour is implemented by the nested fluid classes (spread is a no-op).
 */
public class ZpPortalBlock extends LiquidBlock {
    public ZpPortalBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    /** 1.7.10: the portal fluid cannot be scooped with a bucket. */
    @Override
    public net.minecraft.world.item.ItemStack pickupBlock(net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    /** Still portal fluid: never spreads (1.7.10 quanta per block 0). */
    public static class PortalFluidSource extends ForgeFlowingFluid.Source {
        public PortalFluidSource(Properties properties) {
            super(properties);
        }

        @Override
        protected void spread(Level level, BlockPos pos, FluidState fluidState) {
            // static fluid
        }

        @Override
        protected boolean canSpreadTo(BlockGetter level, BlockPos fromPos, BlockState fromBlockState, Direction direction,
                                      BlockPos toPos, BlockState toBlockState, FluidState toFluidState, Fluid fluid) {
            return false;
        }
    }

    /** Flowing portal fluid: also never spreads. */
    public static class PortalFluidFlowing extends ForgeFlowingFluid.Flowing {
        public PortalFluidFlowing(Properties properties) {
            super(properties);
        }

        @Override
        protected void spread(Level level, BlockPos pos, FluidState fluidState) {
            // static fluid
        }

        @Override
        protected boolean canSpreadTo(BlockGetter level, BlockPos fromPos, BlockState fromBlockState, Direction direction,
                                      BlockPos toPos, BlockState toBlockState, FluidState toFluidState, Fluid fluid) {
            return false;
        }
    }
}
