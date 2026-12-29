package ru.bouh.zombieplague2.food;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.player.Thirst;

/**
 * 1.7.10 FoodDrinkGlass (DRINK): burps and fills thirst server-side; always returns a glass bottle.
 */
public class FoodDrinkGlass extends FoodZp {
    public FoodDrinkGlass(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.DRINK);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide && livingEntity instanceof Player player) {
            burp(level, player);
            Thirst.getThirst(player).addThirst(this.amount(), this.saturation());
        }
        return new ItemStack(Items.GLASS_BOTTLE);
    }
}
