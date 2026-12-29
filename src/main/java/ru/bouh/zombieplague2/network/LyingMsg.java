package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/**
 * 1.7.10 PacketLying (client -> server) and PacketLyingC (server -> every client tracking the
 * player). The server only rebroadcasts on a change; clients that start tracking the player get
 * the current state from ZpMoveEvents.onStartTracking.
 */
public final class LyingMsg {
    private LyingMsg() {
    }

    /** 1.7.10 PacketLying. */
    public record C2S(boolean lying) {
        public static void encode(C2S message, FriendlyByteBuf buffer) {
            buffer.writeBoolean(message.lying());
        }

        public static C2S decode(FriendlyByteBuf buffer) {
            return new C2S(buffer.readBoolean());
        }

        public static void handle(C2S message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                PlayerMiscData data = PlayerMiscData.getPlayerData(player);
                if (data.isLying() != message.lying()) {
                    data.setLying(message.lying());
                    player.refreshDimensions();
                    ZpNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                            new S2C(player.getId(), message.lying()));
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketLyingC. */
    public record S2C(int entityId, boolean lying) {
        public static void encode(S2C message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.entityId());
            buffer.writeBoolean(message.lying());
        }

        public static S2C decode(FriendlyByteBuf buffer) {
            return new S2C(buffer.readVarInt(), buffer.readBoolean());
        }

        public static void handle(S2C message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ru.bouh.zombieplague2.client.ZpClientPacketHandlers.lyingC(message.entityId(), message.lying())));
            context.setPacketHandled(true);
        }
    }
}
