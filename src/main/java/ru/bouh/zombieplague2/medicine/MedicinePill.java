package ru.bouh.zombieplague2.medicine;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 MedicinePill: EAT animation, default 32-tick duration; on finish consumes one item,
 * plays random.burp (0.5 volume, 0.9 + rnd * 0.1 pitch) and applies/removes the configured effects.
 */
public class MedicinePill extends MedicineZp {
    private final LegacyPotionEffect[] effects;

    public MedicinePill(Properties properties, LegacyPotionEffect... effects) {
        super(properties);
        this.effects = effects;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_BURP,
                        SoundSource.PLAYERS, 0.5F, 0.9F + level.random.nextFloat() * 0.1F);
                for (LegacyPotionEffect effect : this.effects) {
                    effect.applyTo(player);
                }
            }
        }
        return stack;
    }
}
