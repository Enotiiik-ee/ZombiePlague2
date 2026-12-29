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
 * 1.7.10 MedicineSyringe: use duration 32 ticks, BLOCK animation; on finish applies (or removes,
 * for duration -1) the configured potion effects on the player; hitting a living entity applies them
 * to the target and consumes one item. Right click on a block returns false in 1.7.10.
 * Sound: zombieplague2:syringe, 1.0 volume, 0.9 + rnd * 0.1 pitch (played server-side).
 */
public class MedicineSyringe extends MedicineZp {
    private final LegacyPotionEffect[] effects;

    public MedicineSyringe(Properties properties, LegacyPotionEffect... effects) {
        super(properties);
        this.effects = effects;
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
            if (!level.isClientSide) {
                for (LegacyPotionEffect effect : this.effects) {
                    effect.applyTo(player);
                }
                level.playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.SYRINGE,
                        SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
            }
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.isAlive()) {
            stack.shrink(1);
            if (!target.level().isClientSide) {
                for (LegacyPotionEffect effect : this.effects) {
                    effect.applyTo(target);
                }
                target.level().playSound(null, target.getX(), target.getY(), target.getZ(), ZpSounds.SYRINGE,
                        SoundSource.PLAYERS, 1.0F, 0.9F + target.level().random.nextFloat() * 0.1F);
            }
        }
        return false;
    }
}
