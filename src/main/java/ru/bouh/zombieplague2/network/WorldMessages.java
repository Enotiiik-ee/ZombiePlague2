package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.server.level.ServerLevel;
import ru.bouh.zombieplague2.client.ZpClientPacketHandlers;

/**
 * 1.7.10 PacketDay (server7NightEnabled + day counter of WorldSaveDay) and PacketSound
 * (ambient sound id 0..5). Both are sent to a whole dimension.
 */
public final class WorldMessages {
    private WorldMessages() {
    }

    public record Day(boolean server7NightEnabled, int day) {
        public static void encode(Day m, FriendlyByteBuf buf) {
            buf.writeBoolean(m.server7NightEnabled());
            buf.writeInt(m.day());
        }

        public static Day decode(FriendlyByteBuf buf) {
            return new Day(buf.readBoolean(), buf.readInt());
        }

        public static void handle(Day m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.worldDay(m.server7NightEnabled(), m.day())));
            ctx.setPacketHandled(true);
        }
    }

    public record Sound(int id) {
        public static void encode(Sound m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.id());
        }

        public static Sound decode(FriendlyByteBuf buf) {
            return new Sound(buf.readVarInt());
        }

        public static void handle(Sound m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.worldSound(m.id())));
            ctx.setPacketHandled(true);
        }
    }

    public static void sendDayToDimension(ServerLevel level, boolean server7NightEnabled, int day) {
        ZpNetwork.CHANNEL.send(PacketDistributor.DIMENSION.with(level::dimension), new Day(server7NightEnabled, day));
    }

    public static void sendSoundToDimension(ServerLevel level, int id) {
        ZpNetwork.CHANNEL.send(PacketDistributor.DIMENSION.with(level::dimension), new Sound(id));
    }

    public static void sendSoundToPlayer(net.minecraft.server.level.ServerPlayer player, int id) {
        ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Sound(id));
    }
}
