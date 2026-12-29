package ru.bouh.zombieplague2.items;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 ItemCrowbar:
 * - getStrVsBlock: scrap 5.25, materials plants/vine/coral/leaves/gourd 1.5, otherwise 1.0;
 * - canHarvestBlock: cobweb and scrap only;
 * - onBlockDestroyed: scrap costs 5 durability, any block with hardness != 0 costs 2 (handled here).
 */
public class CrowbarItem extends SwordItem {
    public CrowbarItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(ZpBlocks.SCRAP.get())) {
            return 5.25F;
        }
        if (isPlantLike(state)) {
            return 1.5F;
        }
        return 1.0F;
    }

    // 1.7.10 materials: plants, vine, coral (cactus), leaves, gourd (pumpkin/melon) -> expressed via tags/blocks in 1.20.1
    private static boolean isPlantLike(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.is(BlockTags.SAPLINGS) || state.is(BlockTags.CROPS)
                || state.is(BlockTags.FLOWERS)
                || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN) || state.is(Blocks.DEAD_BUSH) || state.is(Blocks.VINE)
                || state.is(Blocks.CACTUS) || state.is(Blocks.PUMPKIN) || state.is(Blocks.MELON)
                || state.is(Blocks.CARVED_PUMPKIN) || state.is(Blocks.JACK_O_LANTERN);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return state.is(Blocks.COBWEB) || state.is(ZpBlocks.SCRAP.get());
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (state.is(ZpBlocks.SCRAP.get())) {
            stack.hurtAndBreak(5, entity, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        } else if (state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, entity, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
        return true;
    }
}
