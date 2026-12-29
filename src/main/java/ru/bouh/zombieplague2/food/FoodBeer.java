package ru.bouh.zombieplague2.food;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.medicine.ZpPotions;
import ru.bouh.zombieplague2.player.Thirst;

/**
 * 1.7.10 FoodBeer (DRINK): consumes one item; server side: thirst, strength (5) 150, nausea (9) 900,
 * antiradiation (33) 500, adrenaline (29) 500, persistentData radiation = max(radiation - 35, 0),
 * nausea += 20. 1.7.10 also triggers the "alcohol" achievement (stage H).
 */
public class FoodBeer extends FoodZp {
    public FoodBeer(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.DRINK);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                ru.bouh.zombieplague2.achievements.AchievementManager.instance.triggerAchievement(
                        ru.bouh.zombieplague2.achievements.AchievementManager.instance.alcohol, player);
                Thirst.getThirst(player).addThirst(this.amount(), this.saturation());
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(5), 150));
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(9), 900));
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(33), 500));
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(29), 500));
                CompoundTag data = player.getPersistentData();
                data.putInt("radiation", Math.max(data.getInt("radiation") - 35, 0));
                data.putInt("nausea", data.getInt("nausea") + 20);
            }
        }
        return stack;
    }
}
