package ru.bouh.zombieplague2.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.medicine.ZpPotions;
import ru.bouh.zombieplague2.player.Hunger;

/**
 * 1.7.10 FoodRottenApple (FOOD): consumes one item, burps; server side adds hunger,
 * persistentData nausea += 15 and one random effect out of 5 cases: poison (19) 200,
 * hunger (17) 300, nausea (9) 300, dehydration (31) 300, nothing.
 */
public class FoodRottenApple extends FoodZp {
    public FoodRottenApple(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.FOOD);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                burp(level, player);
                Hunger.getHunger(player).addHunger(this.amount(), this.saturation(), true);
                addNausea(player, 15);
                switch (level.random.nextInt(5)) {
                    case 0 -> player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(19), 200));
                    case 1 -> player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(17), 300));
                    case 2 -> player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(9), 300));
                    case 3 -> player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(31), 300));
                    default -> {
                    }
                }
            }
        }
        return stack;
    }
}
