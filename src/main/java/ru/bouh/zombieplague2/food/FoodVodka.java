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
 * 1.7.10 FoodVodka (DRINK): consumes one item; server side: thirst, strength (5) 300, nausea (9) 1800,
 * antiradiation (33) 900, adrenaline (29) 900, persistentData radiation = max(radiation - 70, 0),
 * nausea += 40. 1.7.10 also triggers the "alcohol" achievement (stage H).
 */
public class FoodVodka extends FoodZp {
    public FoodVodka(Properties properties, int amount, float saturation, boolean wolfFood) {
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
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(5), 300));
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(9), 1800));
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(33), 900));
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(29), 900));
                CompoundTag data = player.getPersistentData();
                data.putInt("radiation", Math.max(data.getInt("radiation") - 70, 0));
                data.putInt("nausea", data.getInt("nausea") + 40);
            }
        }
        return stack;
    }
}
