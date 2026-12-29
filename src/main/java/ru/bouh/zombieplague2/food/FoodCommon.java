package ru.bouh.zombieplague2.food;

/** 1.7.10 FoodCommon (FoodZp, FoodType.FOOD). */
public class FoodCommon extends FoodZp {
    public FoodCommon(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.FOOD);
    }
}
