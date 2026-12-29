package ru.bouh.zombieplague2.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.medicine.ZpPotions;
import ru.bouh.zombieplague2.player.Hunger;

/**
 * 1.7.10 FoodFish (FOOD, canned fish): consumes one item, burps; server side adds hunger and with a
 * 1/10 chance gives poison (19) for 200 ticks.
 */
public class FoodFish extends FoodZp {
    public FoodFish(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.FOOD);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                burp(level, player);
                Hunger.getHunger(player).addHunger(this.amount(), this.saturation(), true);
                if (level.random.nextInt(10) == 0) {
                    player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(19), 200));
                }
            }
        }
        return stack;
    }
}
