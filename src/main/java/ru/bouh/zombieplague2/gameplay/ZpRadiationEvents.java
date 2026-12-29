package ru.bouh.zombieplague2.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.registry.ZpBlocks;
import ru.bouh.zombieplague2.registry.ZpEffects;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.utils.EntityUtils;

/** Player exposure from the legacy radiation blocks and inventory items. Biomes and mobs are separate sources. */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpRadiationEvents {
    private ZpRadiationEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide || !player.isAlive() || player.isSpectator()) return;

        boolean high = isHighExposure(player);
        boolean low = !high && isLowExposure(player);
        int tick = player.tickCount;
        CompoundTag data = player.getPersistentData();
        int dose = data.getInt("radiation");
        boolean antidote = player.hasEffect(ZpEffects.ANTIRADIATION.get());

        if (high || low) {
            if (tick % (high ? 100 : 180) == 0) damage(player, find(player, ZpItems.DOSIMETER.get()));
            ItemStack filter = find(player, ZpItems.CBS.get());
            boolean protectedBySuit = !filter.isEmpty() && (EntityUtils.isInRadSuit(player) || EntityUtils.isInIndCostume(player));
            if (protectedBySuit) {
                if (tick % (high ? 100 : 200) == 0) {
                    player.getInventory().hurtArmor(player.damageSources().generic(), 4.0F, new int[] {0, 1, 2, 3});
                    damage(player, filter);
                }
            } else if (!player.isCreative() && high && dose < 480 && tick % (antidote ? 8 : 3) == 0) {
                dose++;
            } else if (!player.isCreative() && low && !antidote && dose < 240 && tick % 6 == 0) {
                dose++;
            }
        }

        if ((!high && !low || antidote) && tick % 20 == 0 && dose > 0) dose--;
        if (dose > 0 && tick % 200 == 0) damage(player, find(player, ZpItems.DOSIMETER.get()));
        if (dose != data.getInt("radiation")) data.putInt("radiation", dose);
    }

    public static boolean isHighExposure(Player player) {
        return !find(player, ZpItems.URAN_MATERIAL.get()).isEmpty() || overlaps(player, ZpBlocks.RADIATION2.get());
    }

    public static boolean isLowExposure(Player player) {
        return !find(player, ZpItems.URANIUM_ITEM.get()).isEmpty() || overlaps(player, ZpBlocks.RADIATION1.get());
    }

    public static boolean hasDosimeter(Player player) {
        return !find(player, ZpItems.DOSIMETER.get()).isEmpty();
    }

    private static ItemStack find(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static void damage(Player player, ItemStack stack) {
        if (!stack.isEmpty()) stack.hurtAndBreak(1, player, ignored -> {});
    }

    static boolean overlaps(Player player, Block block) {
        AABB box = player.getBoundingBox();
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = new BlockPos(Mth.floor(box.maxX + 0.999) - 1,
                Mth.floor(box.maxY + 0.999) - 1, Mth.floor(box.maxZ + 0.999) - 1);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (player.level().getBlockState(pos).is(block)) return true;
        }
        return false;
    }
}
