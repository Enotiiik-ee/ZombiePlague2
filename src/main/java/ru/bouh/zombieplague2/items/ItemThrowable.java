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
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.entity.projectile.EntityThrowableZPBase;

/**
 * 1.7.10 ru.BouH_.items.misc.ItemThrowable: right click throws at once with a 20-tick cooldown
 * ("cdThrow" in the player's persistent data, decremented in inventoryTick).
 */
public class ItemThrowable extends Item {
    @FunctionalInterface
    public interface Factory<T extends EntityThrowableZPBase> {
        T create(Level level, LivingEntity thrower, float speed, float inaccuracy);
    }

    private final Factory<? extends EntityThrowableZPBase> factory;
    private final float speed;
    private final float inaccuracy;

    public ItemThrowable(Properties properties, Factory<? extends EntityThrowableZPBase> factory, float speed, float inaccuracy) {
        super(properties);
        this.factory = factory;
        this.speed = speed;
        this.inaccuracy = inaccuracy;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player.getPersistentData().getInt("cdThrow") <= 0) {
            // 1.7.10: world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (rand * 0.4F + 0.8F))
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                    SoundSource.PLAYERS, 0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));
            stack.shrink(1);
            player.getPersistentData().putInt("cdThrow", 20);
            level.addFreshEntity(this.getEntity(level, player));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player) {
            int cd = player.getPersistentData().getInt("cdThrow");
            if (cd > 0) {
                player.getPersistentData().putInt("cdThrow", cd - 1);
            }
        }
    }

    protected EntityThrowableZPBase getEntity(Level level, Player player) {
        return this.factory.create(level, player, this.speed, this.inaccuracy);
    }
}
