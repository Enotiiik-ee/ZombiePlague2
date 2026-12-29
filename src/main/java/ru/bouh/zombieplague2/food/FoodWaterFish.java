package ru.bouh.zombieplague2.food;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Legacy raw jellyfish and leeches can poison the player; the other fish cannot. */
public final class FoodWaterFish extends FoodZp {
    public FoodWaterFish(Properties properties) {
        super(properties, 16, 0.75F, false, FoodType.FOOD);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player && level.random.nextFloat() <= 0.3F) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 60));
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
