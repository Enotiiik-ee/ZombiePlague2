package ru.bouh.zombieplague2.medicine;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 MedicineCoke: 32 ticks, BLOCK animation; consumes one item, plays zombieplague2:cloth,
 * applies nausea (7200), speed (2400), strength II (3600, amplifier 1), hunger (600), dehydration (600).
 */
public class MedicineCoke extends MedicineZp {
    public MedicineCoke(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.CLOTH,
                        SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
                LegacyPotionEffect.of(9, 7200).applyTo(player);
                LegacyPotionEffect.of(1, 2400).applyTo(player);
                new LegacyPotionEffect(5, 3600, 1).applyTo(player);
                LegacyPotionEffect.of(17, 600).applyTo(player);
                LegacyPotionEffect.of(31, 600).applyTo(player);
            }
        }
        return stack;
    }
}
