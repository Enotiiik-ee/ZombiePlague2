package ru.bouh.zombieplague2.items;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.entity.projectile.EntityThrowableZPBase;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 ru.BouH_.items.misc.ItemGrenade: hold use for 20 ticks, then release to throw.
 * Throwing the fragmentation grenade triggers the "grenade" achievement.
 */
public class ItemGrenade extends Item {
    private final ItemThrowable.Factory<? extends EntityThrowableZPBase> factory;
    private final float speed;
    private final float inaccuracy;

    public ItemGrenade(Properties properties, ItemThrowable.Factory<? extends EntityThrowableZPBase> factory,
                       float speed, float inaccuracy) {
        super(properties);
        this.factory = factory;
        this.speed = speed;
        this.inaccuracy = inaccuracy;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 20;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (level.isClientSide || !(living instanceof Player player)) {
            return;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS, 0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));
        stack.shrink(1);
        if (this == ZpItems.FRAG_GRENADE.get()) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.grenade, player);
        }
        level.addFreshEntity(this.getEntity(level, player));
    }

    protected EntityThrowableZPBase getEntity(Level level, Player player) {
        return this.factory.create(level, player, this.speed, this.inaccuracy);
    }
}
