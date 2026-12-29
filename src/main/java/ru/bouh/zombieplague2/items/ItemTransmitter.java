package ru.bouh.zombieplague2.items;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.gameplay.ZpWorldManager;
import ru.bouh.zombieplague2.misc.EmptyTeleporter;

/**
 * 1.7.10 ru.BouH_.items.tools.ItemTransmitter: hold use for 200 ticks (blocking pose); taking
 * damage cancels the use (player.hurtTime > 0). On completion server side: refuses with
 * "misc.travel.error.sky" when the sky is not visible, otherwise records "transmitterTime",
 * moves the player between overworld and dim 2 with EmptyTeleport and spends one durability.
 * Tooltip shows the current dimension name ("dimension.pz" / "dimension.nw", else "&lt;error&gt;").
 */
public class ItemTransmitter extends Item {
    public ItemTransmitter(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ResourceKey<Level> dim = level.dimension();
        if (dim == Level.OVERWORLD || dim == ZpWorldManager.DIM2) {
            player.startUsingItem(hand);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 200;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        if (living instanceof Player player && player.hurtTime > 0) {
            player.getPersistentData().putInt("itemUsed", 20);
            player.stopUsingItem();
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (!(living instanceof Player player)) {
            return stack;
        }
        ResourceKey<Level> target = player.level().dimension() == Level.OVERWORLD
                ? ZpWorldManager.DIM2 : Level.OVERWORLD;
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockPos pos = serverPlayer.blockPosition();
            if (!level.canSeeSky(pos)) {
                serverPlayer.displayClientMessage(
                        Component.translatable("misc.travel.error.sky").withStyle(ChatFormatting.RED), false);
                return stack;
            }
            serverPlayer.getPersistentData().putLong("transmitterTime", level.getGameTime());
            ServerLevel dest = serverPlayer.server.getLevel(target);
            if (dest != null) {
                InteractionHand hand = serverPlayer.getUsedItemHand();
                serverPlayer.changeDimension(dest, new EmptyTeleporter());
                stack.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(hand));
                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ResourceKey<Level> dim = level == null ? null : level.dimension();
        Component name;
        if (dim == Level.OVERWORLD) {
            name = Component.translatable("dimension.pz");
        } else if (dim == ZpWorldManager.DIM2) {
            name = Component.translatable("dimension.nw");
        } else {
            name = Component.literal("<error>");
        }
        tooltip.add(name.copy().withStyle(ChatFormatting.GRAY));
    }
}
