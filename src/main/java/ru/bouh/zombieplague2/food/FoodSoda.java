package ru.bouh.zombieplague2.food;

import net.minecraft.world.item.ItemStack;

/** 1.7.10 FoodSoda (DRINK, use duration 25 ticks). */
public class FoodSoda extends FoodZp {
    public FoodSoda(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.DRINK);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 25;
    }
}
