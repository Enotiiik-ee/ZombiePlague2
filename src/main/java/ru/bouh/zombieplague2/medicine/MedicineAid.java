package ru.bouh.zombieplague2.medicine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 MedicineAid (first aid kit): 86 ticks, BLOCK animation; consumes one item, plays
 * zombieplague2:cloth, removes bleeding (28), heals 50, grants regeneration (10) for 200 ticks and
 * resets the persistentData counters nausea and toxin to 0.
 */
public class MedicineAid extends MedicineZp {
    public MedicineAid(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 86;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player) {
            stack.shrink(1);
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.CLOTH,
                        SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
                player.removeEffect(ZpPotions.byLegacyId(28));
                player.heal(50.0F);
                player.addEffect(new MobEffectInstance(ZpPotions.byLegacyId(10), 200));
                CompoundTag data = player.getPersistentData();
                data.putInt("nausea", 0);
                data.putInt("toxin", 0);
            }
        }
        return stack;
    }
}
