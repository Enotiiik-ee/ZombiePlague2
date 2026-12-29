package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.client.ZpClientPacketHandlers;

/**
 * 1.7.10 PacketFogCheck (boolean isStarted, boolean forceStart, float depth) and PacketRainCheck
 * (boolean isStarted, boolean forceStart, float rainStrength, float cloudStrength). The client
 * logic lives in ZpClientPacketHandlers.weatherFogCheck / weatherRainCheck.
 */
public final class WeatherMessages {
    private WeatherMessages() {
    }

    public record FogCheck(boolean isStarted, boolean forceStart, float depth) {
        public static void encode(FogCheck m, FriendlyByteBuf buf) {
            buf.writeBoolean(m.isStarted());
            buf.writeBoolean(m.forceStart());
            buf.writeFloat(m.depth());
        }

        public static FogCheck decode(FriendlyByteBuf buf) {
            return new FogCheck(buf.readBoolean(), buf.readBoolean(), buf.readFloat());
        }

        public static void handle(FogCheck m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.weatherFogCheck(m.isStarted(), m.forceStart(), m.depth())));
            ctx.setPacketHandled(true);
        }
    }

    public record RainCheck(boolean isStarted, boolean forceStart, float rainStrength, float cloudStrength) {
        public static void encode(RainCheck m, FriendlyByteBuf buf) {
            buf.writeBoolean(m.isStarted());
            buf.writeBoolean(m.forceStart());
            buf.writeFloat(m.rainStrength());
            buf.writeFloat(m.cloudStrength());
        }

        public static RainCheck decode(FriendlyByteBuf buf) {
            return new RainCheck(buf.readBoolean(), buf.readBoolean(), buf.readFloat(), buf.readFloat());
        }

        public static void handle(RainCheck m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.weatherRainCheck(m.isStarted(), m.forceStart(),
                            m.rainStrength(), m.cloudStrength())));
            ctx.setPacketHandled(true);
        }
    }

    public static void sendFogCheckToPlayer(ServerPlayer player, boolean isStarted, boolean forceStart, float depth) {
        ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new FogCheck(isStarted, forceStart, depth));
    }

    public static void sendFogCheckToDimension(ResourceKey<Level> dimension, boolean isStarted, boolean forceStart, float depth) {
        ZpNetwork.CHANNEL.send(PacketDistributor.DIMENSION.with(() -> dimension),
                new FogCheck(isStarted, forceStart, depth));
    }

    public static void sendRainCheckToPlayer(ServerPlayer player, boolean isStarted, boolean forceStart,
            float rainStrength, float cloudStrength) {
        ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new RainCheck(isStarted, forceStart, rainStrength, cloudStrength));
    }

    public static void sendRainCheckToDimension(ResourceKey<Level> dimension, boolean isStarted, boolean forceStart,
            float rainStrength, float cloudStrength) {
        ZpNetwork.CHANNEL.send(PacketDistributor.DIMENSION.with(() -> dimension),
                new RainCheck(isStarted, forceStart, rainStrength, cloudStrength));
    }
}
