package ru.bouh.zombieplague2.items;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Legacy crafting tools return to the grid with one extra point of damage. */
public final class CraftingToolItem extends Item {
    private final boolean wearsOnUse;

    public CraftingToolItem(Properties properties, boolean wearsOnUse) {
        super(properties);
        this.wearsOnUse = wearsOnUse;
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        // The legacy crafting slot discarded the remainder only above max damage.
        return stack.getDamageValue() >= stack.getMaxDamage() ? ItemStack.EMPTY : wornStack(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        return this.wearsOnUse ? wornStack(stack) : super.finishUsingItem(stack, level, entity);
    }

    private ItemStack wornStack(ItemStack input) {
        ItemStack result = new ItemStack(this);
        result.setDamageValue(input.getDamageValue() + 1);
        return result;
    }
}
