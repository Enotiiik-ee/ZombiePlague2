package ru.bouh.zombieplague2.items;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.player.skills.Skill;
import ru.bouh.zombieplague2.player.skills.SkillManager;
import ru.bouh.zombieplague2.registry.ZpSounds;

/** 1.7.10 ru.BouH_.items.misc.ItemBookSkill. */
public final class SkillBookItem extends Item {
    private static final int READ_TICKS = 120;
    private static final int MAX_SKILL_XP = 125;

    private final Skill skill;

    public SkillBookItem(Properties properties, Skill skill) {
        super(properties.stacksTo(1));
        this.skill = skill;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return READ_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isCreative()) {
            return InteractionResultHolder.pass(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player) || stack.isEmpty()) {
            return stack;
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ZpSounds.BOOK.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        stack.shrink(1);
        // Creative cannot start reading, but a mode change during the read can still reach here.
        if (!player.isCreative()) {
            if (SkillManager.instance.isMaxSkill(this.skill, player)) {
                player.giveExperiencePoints(MAX_SKILL_XP);
            } else {
                SkillManager.instance.addSkillPoints(this.skill, player, 1);
            }
        }
        return stack;
    }
}
