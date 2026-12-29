package ru.bouh.zombieplague2.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.medicine.ZpPotions;
import ru.bouh.zombieplague2.player.Hunger;

/**
 * 1.7.10 FoodCan (FOOD): consumes one item, burps; server side adds hunger and with a 1/20 chance
 * gives nausea (9) for 240 ticks. 1.7.10 also triggers the "badCan" achievement (stage H).
 */
public class FoodCan extends FoodZp {
    public FoodCan(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.FOOD);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                burp(level, player);
                Hunger.getHunger(player).addHunger(this.amount(), this.saturation(), true);
                if (level.random.nextInt(20) == 0) {
                    player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(9), 240));
                    ru.bouh.zombieplague2.achievements.AchievementManager.instance.triggerAchievement(
                            ru.bouh.zombieplague2.achievements.AchievementManager.instance.badCan, player);
                }
            }
        }
        return stack;
    }
}
