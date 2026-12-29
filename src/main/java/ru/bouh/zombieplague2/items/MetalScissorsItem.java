package ru.bouh.zombieplague2.items;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 ItemMetalScissors (ItemsZp.m_scissors, 16 durability, stack 1, tools tab):
 * - getStrVsBlock: mine 1.5, wire (MaterialZp.wire) 2.0, otherwise 1.0;
 * - canHarvestBlock: only wire;
 * - onBlockDestroyed: mine costs 1 durability, wire_reinforced costs 2, other wire costs 1;
 *   any other block uses the default 1 durability damage.
 */
public class MetalScissorsItem extends Item {
    public MetalScissorsItem(Properties properties) {
        super(properties);
    }

    private static boolean isWire(BlockState state) {
        return state.is(ZpBlocks.WIRE.get()) || state.is(ZpBlocks.WIRE_STAGE2.get())
                || state.is(ZpBlocks.WIRE_REINFORCED.get()) || state.is(ZpBlocks.WIRE3.get());
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(ZpBlocks.MINE.get())) {
            return 1.5F;
        }
        return isWire(state) ? 2.0F : 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return isWire(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (state.is(ZpBlocks.MINE.get())) {
            stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
            return true;
        }
        if (!isCorrectToolForDrops(state)) {
            return super.mineBlock(stack, level, state, pos, entity);
        }
        stack.hurtAndBreak(state.is(ZpBlocks.WIRE_REINFORCED.get()) ? 2 : 1, entity,
                e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        return true;
    }
}
