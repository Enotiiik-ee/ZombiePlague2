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
 * 1.7.10 MedicineBandage: 42 ticks, BLOCK animation. A damageable bandage (military_bandage,
 * 5 durability) loses 1 durability server-side, a plain one is consumed. Plays zombieplague2:cloth;
 * when the player bleeds (28): amplifier 0 removes it completely (1.7.10 also triggers the "doctor"
 * achievement - AchievementManager is ported in stage H), otherwise the bleeding is re-applied
 * for 1200 ticks with amplifier - 1.
 */
public class MedicineBandage extends MedicineZp {
    public MedicineBandage(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 42;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            if (stack.isDamageableItem()) {
                if (!level.isClientSide) {
                    stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
                }
            } else {
                stack.shrink(1);
            }
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.CLOTH,
                        SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
                MobEffectInstance bleeding = player.getEffect(ZpPotions.byLegacyId(28));
                if (bleeding != null) {
                    int amplifier = bleeding.getAmplifier();
                    player.removeEffect(ZpPotions.byLegacyId(28));
                    if (amplifier != 0) {
                        player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(28), 1200, amplifier - 1));
                    } else {
                        ru.bouh.zombieplague2.achievements.AchievementManager.instance.triggerAchievement(
                                ru.bouh.zombieplague2.achievements.AchievementManager.instance.doctor, player);
                    }
                }
            }
        }
        return stack;
    }
}
