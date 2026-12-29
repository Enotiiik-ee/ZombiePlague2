package ru.bouh.zombieplague2.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.medicine.ZpPotions;
import ru.bouh.zombieplague2.player.Thirst;

/**
 * 1.7.10 FoodMemElixir (DRINK, medicine tab): consumes one item; server side: nausea (9) 6000,
 * thirst, resets PlayerMiscData deaths / players killed / zombies killed (PlayerMiscData is ported
 * in stage H) and clears the player's experience (progress, level, total).
 */
public class FoodMemElixir extends FoodZp {
    public FoodMemElixir(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.DRINK);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(9), 6000));
                Thirst.getThirst(player).addThirst(this.amount(), this.saturation());
                player.experienceProgress = 0.0F;
                player.experienceLevel = 0;
                player.totalExperience = 0;
            }
        }
        return stack;
    }
}
