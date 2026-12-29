package ru.bouh.zombieplague2.medicine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 MedicineAi2 (AI-2 anti-radiation kit): 86 ticks, BLOCK animation; consumes one item,
 * plays zombieplague2:cloth, removes dehydration (31), poison (19), nausea (9), hunger (17),
 * blindness (15) and resets persistentData counters radiation, nausea and toxin to 0.
 */
public class MedicineAi2 extends MedicineZp {
    public MedicineAi2(Properties properties) {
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
                player.removeEffect(ZpPotions.byLegacyId(31));
                player.removeEffect(ZpPotions.byLegacyId(19));
                player.removeEffect(ZpPotions.byLegacyId(9));
                player.removeEffect(ZpPotions.byLegacyId(17));
                player.removeEffect(ZpPotions.byLegacyId(15));
                CompoundTag data = player.getPersistentData();
                data.putInt("radiation", 0);
                data.putInt("nausea", 0);
                data.putInt("toxin", 0);
            }
        }
        return stack;
    }
}
