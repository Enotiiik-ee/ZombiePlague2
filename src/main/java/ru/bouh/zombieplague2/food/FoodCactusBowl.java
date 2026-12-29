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
 * 1.7.10 FoodCactusBowl (FOOD): fills thirst (yes, through Thirst), applies dehydration (31) 600 and
 * hunger (17) 200 server-side; always returns a bowl.
 */
public class FoodCactusBowl extends FoodZp {
    public FoodCactusBowl(Properties properties, int amount, float saturation, boolean wolfFood) {
        super(properties, amount, saturation, wolfFood, FoodType.FOOD);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide && livingEntity instanceof Player player) {
            Thirst.getThirst(player).addThirst(this.amount(), this.saturation());
            player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(31), 600));
            player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(17), 200));
        }
        return new ItemStack(Items.BOWL);
    }
}
