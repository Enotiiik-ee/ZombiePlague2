package ru.bouh.zombieplague2.items;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.registry.ZpSounds;

/** Opens the legacy brass and steel material bundles after a 10-tick hold. */
public final class MaterialBundleItem extends Item {
    private final Supplier<Item> secondMaterial;
    private final int amount;

    public MaterialBundleItem(Properties properties, Supplier<Item> secondMaterial, int amount) {
        super(properties);
        this.secondMaterial = secondMaterial;
        this.amount = amount;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 10;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.CLOTH,
                    SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
            stack.shrink(1);
            giveOrDrop(player, new ItemStack(Items.IRON_INGOT, this.amount));
            giveOrDrop(player, new ItemStack(this.secondMaterial.get(), this.amount));
        }
        return stack;
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        player.getInventory().add(stack);
        if (!stack.isEmpty()) {
            player.spawnAtLocation(stack, 1.0F);
        }
    }
}
