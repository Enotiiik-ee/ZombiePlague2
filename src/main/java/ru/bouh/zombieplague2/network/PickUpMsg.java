package ru.bouh.zombieplague2.network;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkEvent;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/**
 * 1.7.10 PacketPickUp(idItem): the client presses F on the selected item entity, the server
 * checks that the item lies within 2 blocks (plus the vehicle's box when riding) and picks it up.
 * 1.7.10 PacketClientSettings(pickUpOnF): the pick-up-on-F option is synced to the server;
 * while it is on, the vanilla walk-over pickup is cancelled on the server.
 */
public final class PickUpMsg {
    private PickUpMsg() {
    }

    /** 1.7.10 PacketPickUp. */
    public record PickUp(int entityId) {
        public static void encode(PickUp message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.entityId());
        }

        public static PickUp decode(FriendlyByteBuf buffer) {
            return new PickUp(buffer.readVarInt());
        }

        public static void handle(PickUp message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                Entity entity = player.level().getEntity(message.entityId());
                if (!(entity instanceof ItemEntity entityItem)) {
                    return;
                }
                if (entityItem.isRemoved() || !player.isAlive()) {
                    return;
                }
                AABB box;
                Entity vehicle = player.getVehicle();
                if (vehicle != null && !vehicle.isRemoved()) {
                    box = player.getBoundingBox().minmax(vehicle.getBoundingBox())
                            .inflate(2.0, 2.0, 2.0).move(0.0, player.getEyeHeight() - 1.62F, 0.0);
                } else {
                    box = player.getBoundingBox().inflate(2.0, 0.5, 2.0)
                            .move(0.0, player.getEyeHeight() - 1.62F, 0.0);
                }
                List<ItemEntity> list = player.level().getEntitiesOfClass(ItemEntity.class, box);
                if (list.contains(entityItem)) {
                    pickUpItem(entityItem, player);
                }
            });
            context.setPacketHandled(true);
        }

        private static void pickUpItem(ItemEntity entityItem, ServerPlayer player) {
            if (entityItem.hasPickUpDelay()) {
                return;
            }
            ItemStack itemstack = entityItem.getItem();
            int i = itemstack.getCount();
            ItemStack copy = itemstack.copy();
            if (player.getInventory().add(itemstack)) {
                int picked = i - itemstack.getCount();
                copy.setCount(picked);
                ForgeEventFactory.firePlayerItemPickupEvent(player, entityItem, copy);
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                        ((player.level().random.nextFloat() - player.level().random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                player.take(entityItem, picked);
                if (itemstack.isEmpty()) {
                    entityItem.discard();
                }
                player.onItemPickup(entityItem);
            }
        }
    }

    /** 1.7.10 PacketClientSettings. */
    public record ClientSettings(boolean pickUpOnF) {
        public static void encode(ClientSettings message, FriendlyByteBuf buffer) {
            buffer.writeBoolean(message.pickUpOnF());
        }

        public static ClientSettings decode(FriendlyByteBuf buffer) {
            return new ClientSettings(buffer.readBoolean());
        }

        public static void handle(ClientSettings message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    PlayerMiscData.getPlayerData(player).setPickUpOnF(message.pickUpOnF());
                }
            });
            context.setPacketHandled(true);
        }
    }
}
