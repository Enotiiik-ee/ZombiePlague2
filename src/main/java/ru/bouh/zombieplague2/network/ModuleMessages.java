package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;

/**
 * 1.7.10 PacketSetModule / PacketClearModule: the module screen (GuiModules) installs a module
 * from the player's inventory or removes the current one from the held gun.
 */
public final class ModuleMessages {
    private ModuleMessages() {
    }

    /** 1.7.10 PacketSetModule(modId). */
    public record SetModule(int modId) {
        public static void encode(SetModule message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.modId());
        }

        public static SetModule decode(FriendlyByteBuf buffer) {
            return new SetModule(buffer.readVarInt());
        }

        public static void handle(SetModule message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                ItemStack stack = player.getMainHandItem();
                if (stack.isEmpty() || !stack.hasTag() || !(stack.getItem() instanceof AGunBase gun)) {
                    return;
                }
                ItemModule module = ItemModule.getModById(message.modId());
                if (module == null) {
                    return;
                }
                int slot = -1;
                for (int i = 0; i < player.getInventory().items.size(); i++) {
                    ItemStack candidate = player.getInventory().items.get(i);
                    if (!candidate.isEmpty() && candidate.getItem() == module) {
                        slot = i;
                        break;
                    }
                }
                if (slot < 0) {
                    return;
                }
                ItemStack modStack = player.getInventory().items.get(slot);
                modStack.shrink(1);
                switch (module.getEnumModule()) {
                    case SCOPE -> gun.setScope(stack, message.modId());
                    case BARREL -> gun.setBarrel(stack, message.modId());
                    case UNDERBARREL -> gun.setUnderBarrel(stack, message.modId());
                }
                gun.onModuleAdded(player, stack, modStack);
            });
            context.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketClearModule(enumModule). */
    public record ClearModule(EnumModule module) {
        public static void encode(ClearModule message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.module().ordinal());
        }

        public static ClearModule decode(FriendlyByteBuf buffer) {
            return new ClearModule(EnumModule.values()[buffer.readVarInt()]);
        }

        public static void handle(ClearModule message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                ItemStack stack = player.getMainHandItem();
                if (!stack.isEmpty() && stack.hasTag() && stack.getItem() instanceof AGunBase gun) {
                    gun.clearModifier(player, stack, message.module());
                }
            });
            context.setPacketHandled(true);
        }
    }
}
