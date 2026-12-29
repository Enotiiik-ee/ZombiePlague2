package ru.bouh.zombieplague2.medicine;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 MedicineTire: 128 ticks, BLOCK animation; consumes one item, plays zombieplague2:cloth;
 * if the player has no tire effect (32) and has broken leg (27) with amplifier 0, applies tire for
 * half of the remaining broken leg duration and removes the broken leg.
 */
public class MedicineTire extends MedicineZp {
    public MedicineTire(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 128;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.CLOTH,
                        SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
                if (!player.hasEffect(ZpPotions.byLegacyId(32))) {
                    MobEffectInstance brokenLeg = player.getEffect(ZpPotions.byLegacyId(27));
                    if (brokenLeg != null && brokenLeg.getAmplifier() == 0) {
                        player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(32),
                                (int) (brokenLeg.getDuration() / 2.0F)));
                        player.removeEffect(ZpPotions.byLegacyId(27));
                    }
                }
            }
        }
        return stack;
    }
}
