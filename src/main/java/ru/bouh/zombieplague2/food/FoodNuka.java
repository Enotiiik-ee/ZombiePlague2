package ru.bouh.zombieplague2.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.medicine.ZpPotions;
import ru.bouh.zombieplague2.player.Thirst;

/**
 * 1.7.10 FoodNuka (DRINK): consumes one item; server side: thirst, persistentData radiation += 25,
 * speed (1) 600, haste (3) 600 with amplifier 1.
 */
public class FoodNuka extends FoodZp {
    public FoodNuka(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.DRINK);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                Thirst.getThirst(player).addThirst(this.amount(), this.saturation());
                addRadiation(player, 25);
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(1), 600));
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(3), 600, 1));
            }
        }
        return stack;
    }
}
