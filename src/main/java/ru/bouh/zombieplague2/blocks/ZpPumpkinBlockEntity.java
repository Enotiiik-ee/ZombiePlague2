package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;

/**
 * 1.7.10 TilePumpkin: on the first tick timer = worldTime + rand(501); when
 * timer &lt;= worldTime - 12000 the block turns into the unlit pumpkin with the same facing
 * and the "random.fizz" sound plays.
 */
public class ZpPumpkinBlockEntity extends BlockEntity {
    private static final int BURN_TICKS = 12000;

    private long timer;

    public ZpPumpkinBlockEntity(BlockPos pos, BlockState state) {
        super(ZpBlockEntities.PUMPKIN.get(), pos, state);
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

    public static void serverTick(Level level, BlockPos pos, BlockState state, ZpPumpkinBlockEntity be) {
        long now = level.getGameTime();
        if (be.timer == 0L) {
            be.timer = now + level.getRandom().nextInt(501);
            be.setChanged();
        }
        if (be.timer <= now - BURN_TICKS) {
            BlockState next = Blocks.CARVED_PUMPKIN.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, state.getValue(HorizontalDirectionalBlock.FACING));
            level.setBlock(pos, next, 2);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F,
                    2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
        }
    }
}
