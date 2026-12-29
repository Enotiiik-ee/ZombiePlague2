package ru.bouh.zombieplague2.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.medicine.ZpPotions;
import ru.bouh.zombieplague2.player.Hunger;

/**
 * 1.7.10 FoodRotMass (FOOD, items tab): consumes one item, burps; server side adds hunger,
 * persistentData nausea += 60 and one random effect out of 5 cases: poison (19) 360,
 * hunger (17) 1800, nausea (9) 2400, dehydration (31) 1800, nothing.
 */
public class FoodRotMass extends FoodZp {
    public FoodRotMass(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.FOOD);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                burp(level, player);
                Hunger.getHunger(player).addHunger(this.amount(), this.saturation(), true);
                addNausea(player, 60);
                switch (level.random.nextInt(5)) {
                    case 0 -> player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(19), 360));
                    case 1 -> player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(17), 1800));
                    case 2 -> player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(9), 2400));
                    case 3 -> player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(31), 1800));
                    default -> {
                    }
                }
            }
        }
        return stack;
    }
}
