package ru.bouh.zombieplague2.items;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 ItemWrench:
 * - getStrVsBlock: scrap 6.0, workbench/furnace 2.0, otherwise 1.0;
 * - canHarvestBlock: scrap, workbench and furnace;
 * - onBlockDestroyed: those three blocks cost 1 durability (handled here), other blocks use the default damage.
 */
public class WrenchItem extends Item {
    public WrenchItem(Properties properties) {
        super(properties);
    }

    private static boolean isWrenchTarget(BlockState state) {
        // 1.7.10 BlockWorkbench (crafting table) and BlockFurnace (furnace + lit furnace)
        return state.is(ZpBlocks.SCRAP.get()) || state.is(Blocks.CRAFTING_TABLE) || state.is(Blocks.FURNACE);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(ZpBlocks.SCRAP.get())) {
            return 6.0F;
        }
        if (state.is(Blocks.CRAFTING_TABLE) || state.is(Blocks.FURNACE)) {
            return 2.0F;
        }
        return 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return isWrenchTarget(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (isWrenchTarget(state)) {
            stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
            return true;
        }
        return super.mineBlock(stack, level, state, pos, entity);
    }
}
