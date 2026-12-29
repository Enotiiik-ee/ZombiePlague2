package ru.bouh.zombieplague2.food;

/** 1.7.10 FoodDrink (FoodZp, FoodType.DRINK). */
public class FoodDrink extends FoodZp {
    public FoodDrink(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.DRINK);
    }
}
