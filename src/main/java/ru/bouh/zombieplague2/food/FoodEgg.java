package ru.bouh.zombieplague2.food;

import net.minecraft.world.item.ItemStack;

/** 1.7.10 FoodEgg (FOOD, use duration 16 ticks). */
public class FoodEgg extends FoodZp {
    public FoodEgg(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.FOOD);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 16;
    }
}
