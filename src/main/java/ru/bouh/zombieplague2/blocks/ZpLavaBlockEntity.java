package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;

/**
 * 1.7.10 TileLava: for a source block (metadata 0 -> LiquidBlock LEVEL 0) the timer is set to
 * worldTime + rand(501) on the first tick; when timer &lt;= worldTime - 6000 the block turns into
 * cobblestone and the "random.fizz" sound plays.
 */
public class ZpLavaBlockEntity extends BlockEntity {
    private static final int COOL_TICKS = 6000;

    private long timer;

    public ZpLavaBlockEntity(BlockPos pos, BlockState state) {
        super(ZpBlockEntities.LAVA_NEW.get(), pos, state);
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

    public static void serverTick(Level level, BlockPos pos, BlockState state, ZpLavaBlockEntity be) {
        if (state.getValue(LiquidBlock.LEVEL) != 0) {
            return;
        }
        long now = level.getGameTime();
        if (be.timer == 0L) {
            be.timer = now + level.getRandom().nextInt(501);
            be.setChanged();
        }
        if (be.timer <= now - COOL_TICKS) {
            level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F,
                    2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
            level.setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 3);
        }
    }
}
