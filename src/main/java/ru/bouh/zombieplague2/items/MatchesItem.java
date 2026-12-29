package ru.bouh.zombieplague2.items;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Legacy matches use ordinary ignition, except that lighting a TNT block costs no durability. */
public final class MatchesItem extends FlintAndSteelItem {
    public MatchesItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.TNT)) {
            return super.useOn(context);
        }
        if (!level.isClientSide) {
            level.removeBlock(pos, false);
            state.onCaughtFire(level, pos, context.getClickedFace(), context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
