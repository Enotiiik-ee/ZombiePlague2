package ru.bouh.zombieplague2.medicine;

import net.minecraft.nbt.CompoundTag;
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
 * 1.7.10 MedicineAntidoteSyringe: 32 ticks, BLOCK animation; consumes one item, plays
 * zombieplague2:syringe, removes slowness (2), mining fatigue (4), nausea (9), hunger (17),
 * poison (19), blindness (15), weakness (18), wither (20), dehydration (31) and resets the
 * persistentData counters nausea and toxin to 0 - on the player or on the hit target.
 */
public class MedicineAntidoteSyringe extends MedicineZp {
    private static final int[] REMOVED_IDS = {2, 4, 9, 17, 19, 15, 18, 20, 31};

    public MedicineAntidoteSyringe(Properties properties) {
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

    private static void cure(LivingEntity entity) {
        for (int id : REMOVED_IDS) {
            entity.removeEffect(ZpPotions.byLegacyId(id));
        }
        CompoundTag data = entity.getPersistentData();
        data.putInt("nausea", 0);
        data.putInt("toxin", 0);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            if (!level.isClientSide) {
                cure(player);
            }
            stack.shrink(1);
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.SYRINGE,
                        SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
            }
        }
        return stack;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.isAlive()) {
            stack.shrink(1);
            if (!target.level().isClientSide) {
                cure(target);
                target.level().playSound(null, target.getX(), target.getY(), target.getZ(), ZpSounds.SYRINGE,
                        SoundSource.PLAYERS, 1.0F, 0.9F + target.level().random.nextFloat() * 0.1F);
            }
        }
        return false;
    }
}
