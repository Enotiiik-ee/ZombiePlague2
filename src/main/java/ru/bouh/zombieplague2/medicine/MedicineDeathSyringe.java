package ru.bouh.zombieplague2.medicine;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 MedicineDeathSyringe: 32 ticks, BLOCK animation. On the player: poison II (900, amp 1),
 * wither (400), nausea (2400). On a hit target: 1.7.10 checks "target instanceof AZombieBase" and
 * then applies only wither II (1200, amp 2); otherwise poison II (900, amp 2), wither (700),
 * nausea (2400). AZombieBase is ported with the zombie entities (stage F); until then every target
 * takes the non-zombie branch. Sound: zombieplague2:syringe.
 */
public class MedicineDeathSyringe extends MedicineZp {
    public MedicineDeathSyringe(Properties properties) {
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
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.SYRINGE,
                        SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
                new LegacyPotionEffect(19, 900, 1).applyTo(player);
                LegacyPotionEffect.of(20, 400).applyTo(player);
                LegacyPotionEffect.of(9, 2400).applyTo(player);
            }
        }
        return stack;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.isAlive()) {
            stack.shrink(1);
            if (!target.level().isClientSide) {
                // Stage F: target instanceof AZombieBase -> only wither (20) 1200 ticks, amplifier 2
                new LegacyPotionEffect(19, 900, 2).applyTo(target);
                LegacyPotionEffect.of(20, 700).applyTo(target);
                LegacyPotionEffect.of(9, 2400).applyTo(target);
                target.level().playSound(null, target.getX(), target.getY(), target.getZ(), ZpSounds.SYRINGE,
                        SoundSource.PLAYERS, 1.0F, 0.9F + target.level().random.nextFloat() * 0.1F);
            }
        }
        return false;
    }
}
