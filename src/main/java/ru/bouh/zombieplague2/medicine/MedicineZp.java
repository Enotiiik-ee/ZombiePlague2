package ru.bouh.zombieplague2.medicine;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

/**
 * 1.7.10 ru.BouH_.items.medicine.MedicineZp extends ItemFood(0, 0.0F, isWolfFood=false, createPoisonRecipe).
 * Every 1.7.10 medicine item is a food item with 0 nutrition and 0 saturation that uses the default
 * 32-tick eating duration. In 1.20.1 the food data lives in Item.Properties (see {@link #props(int)}).
 * The createPoisonRecipe flag only registered a PoisonousFoodRecipe crafting recipe (stage G).
 */
public abstract class MedicineZp extends Item {
    protected MedicineZp(Properties properties) {
        super(properties);
    }

    /**
     * Food properties of 1.7.10 MedicineZp: nutrition 0, saturation modifier 0, not meat.
     * alwaysEdible reproduces 1.7.10 EntityPlayer.canEat: allowEdit (true for a regular survival
     * player) || alwaysEdible || needFood, so pills could be taken with a full hunger bar; in
     * 1.20.1 Player.canEat only checks invulnerable (creative/spectator) || canAlwaysEat || needsFood.
     */
    protected static FoodProperties food() {
        return new FoodProperties.Builder().nutrition(0).saturationMod(0.0F).alwaysEat().build();
    }

    protected static Properties props(int stack) {
        return new Item.Properties().stacksTo(stack).food(food());
    }

    protected static Properties propsDurable(int maxDamage) {
        // 1.7.10 func_77656_e(maxDamage) + func_77625_d(1): durability() sets stack size 1
        return new Item.Properties().durability(maxDamage).food(food());
    }
}
