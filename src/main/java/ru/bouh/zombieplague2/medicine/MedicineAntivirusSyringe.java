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
 * 1.7.10 MedicineAntivirusSyringe: 32 ticks, BLOCK animation; consumes one item, plays
 * zombieplague2:syringe and removes the zombie plague effect (26) from the player or from the hit
 * target. 1.7.10 additionally converted a poisoned zombie villager (EntityZombieCitizen.isVillager
 * &amp;&amp; weakness (18), startConversion(24000)) - EntityZombieCitizen arrives in stage F.
 */
public class MedicineAntivirusSyringe extends MedicineZp {
    public MedicineAntivirusSyringe(Properties properties) {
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
                player.removeEffect(ZpPotions.byLegacyId(26));
            }
        }
        return stack;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.isAlive()) {
            stack.shrink(1);
            if (!target.level().isClientSide) {
                target.level().playSound(null, target.getX(), target.getY(), target.getZ(), ZpSounds.SYRINGE,
                        SoundSource.PLAYERS, 1.0F, 0.9F + target.level().random.nextFloat() * 0.1F);
                target.removeEffect(ZpPotions.byLegacyId(26));
            }
        }
        return false;
    }
}
