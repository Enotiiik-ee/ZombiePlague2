package ru.bouh.zombieplague2.gameplay;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.ItemRocket;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/**
 * 1.7.10 PlayerManager item events.
 * - onPickUp: while the "pick up on F" option is on, the vanilla walk-over pickup
 *   (EntityItemPickupEvent) is cancelled; items are then picked up only with the F key.
 * - onToss: cancels the vanilla toss and spawns the item 0.2 blocks ahead of the player's eyes
 *   at mid-body height with the 1.7.10 velocity (look vector scaled by
 *   -sin((pitch - 90) / 90 * 0.6)) and a 10-tick pickup delay. Rockets get the
 *   "zombieplague2.owner" compound with the thrower's display name (when they have no NBT yet).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpPickUpEvents {
    private ZpPickUpEvents() {
    }

    @SubscribeEvent
    public static void onPickUp(EntityItemPickupEvent event) {
        Player player = event.getEntity();
        if (PlayerMiscData.getPlayerData(player).isPickUpOnF()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onToss(ItemTossEvent event) {
        Player player = event.getPlayer();
        if (player == null) {
            return;
        }
        boolean clientSide = player.level().isClientSide;
        event.setCanceled(true);
        if (clientSide) {
            // the canonical item is spawned by the server and sent to clients
            return;
        }
        ItemStack stack = event.getEntity().getItem();
        if (stack.getItem() instanceof ItemRocket && stack.getTag() == null) {
            CompoundTag ownerTag = new CompoundTag();
            ownerTag.putString("owner", player.getDisplayName().getString());
            stack.getOrCreateTag().put("zombieplague2", ownerTag);
        }
        Vec3 lookVec = player.getViewVector(1.0F);
        double vel = -Mth.sin((player.getXRot() - 90.0F) / 90.0F * 0.6F);
        Level level = player.level();
        ItemEntity item = new ItemEntity(level,
                player.getX() + lookVec.x * 0.2D,
                player.getY() + player.getBbHeight() * 0.5D,
                player.getZ() + lookVec.z * 0.2D,
                stack);
        item.setPickUpDelay(10);
        item.setDeltaMovement(lookVec.x * vel, lookVec.y * vel, lookVec.z * vel);
        level.addFreshEntity(item);
    }
}
