package ru.bouh.zombieplague2.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.medicine.ZpPotions;
import ru.bouh.zombieplague2.player.Thirst;

/**
 * 1.7.10 FoodDrinkStimulator (DRINK, medicine tab): fills thirst, applies speed (1) 7200,
 * haste (3) 7200, strength (5) 1200 server-side; always returns a glass bottle.
 */
public class FoodDrinkStimulator extends FoodZp {
    public FoodDrinkStimulator(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.DRINK);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide && livingEntity instanceof Player player) {
            Thirst.getThirst(player).addThirst(this.amount(), this.saturation());
            player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(1), 7200));
            player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(3), 7200));
            player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(5), 1200));
        }
        return new ItemStack(Items.GLASS_BOTTLE);
    }
}
