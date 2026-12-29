package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;
import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 TileTorch: burns torches down over time.
 *
 * <ul>
 *   <li>on the first tick the timer is set to worldTime + rand(501);</li>
 *   <li>if it is raining at the position, every 20 ticks with 50% chance, or when
 *       timer &lt;= worldTime - 12000, the torch turns into the next stage
 *       (torch1 -> torch2 -> torch3 -> torch4 -> torch5);</li>
 *   <li>the new torch gets timer = old timer + 8200 + rand(501) and the "fizz" sound plays.</li>
 * </ul>
 */
public class ZpTorchBlockEntity extends BlockEntity {
    private static final int BURN_TICKS = 12000;

    private long timer;

    public ZpTorchBlockEntity(BlockPos pos, BlockState state) {
        super(ZpBlockEntities.TORCH.get(), pos, state);
    }

    public void setTimer(long timer) {
        this.timer = timer;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("timer", this.timer);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.timer = tag.getLong("timer");
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ZpTorchBlockEntity be) {
        long now = level.getGameTime();
        if (be.timer == 0L) {
            be.timer = now + level.getRandom().nextInt(501);
            be.setChanged();
        }
        boolean extinguishedByRain = level.isRainingAt(pos) && now % 20L == 0L && level.getRandom().nextBoolean();
        if (extinguishedByRain || be.timer <= now - BURN_TICKS) {
            int stage = ((ZpTorchBlock) state.getBlock()).getStage();
            Block next = switch (stage) {
                case 1 -> ZpBlocks.TORCH2.get();
                case 2 -> ZpBlocks.TORCH3.get();
                case 3 -> ZpBlocks.TORCH4.get();
                default -> ZpBlocks.TORCH5.get();
            };
            BlockState nextState = next.defaultBlockState().setValue(ZpTorchBlock.FACING, state.getValue(ZpTorchBlock.FACING));
            level.setBlock(pos, nextState, 2);
            if (level.getBlockEntity(pos) instanceof ZpTorchBlockEntity nextTorch) {
                nextTorch.setTimer(be.timer + 8200L + level.getRandom().nextInt(501));
            }
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F,
                    2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
        }
    }
}
